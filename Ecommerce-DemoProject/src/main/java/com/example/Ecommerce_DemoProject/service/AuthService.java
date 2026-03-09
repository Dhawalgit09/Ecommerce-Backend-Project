package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.dto.LoginRequestDto;
import com.example.Ecommerce_DemoProject.dto.LoginResponseDto;
import com.example.Ecommerce_DemoProject.dto.RefreshTokenRequestDto;
import com.example.Ecommerce_DemoProject.entity.BlacklistedToken;
import com.example.Ecommerce_DemoProject.entity.User;
import com.example.Ecommerce_DemoProject.entity.UserToken;
import com.example.Ecommerce_DemoProject.enums.TokenType;
import com.example.Ecommerce_DemoProject.exception.*;
import com.example.Ecommerce_DemoProject.repository.BlacklistedTokenRepository;
import com.example.Ecommerce_DemoProject.repository.UserRepository;
import com.example.Ecommerce_DemoProject.repository.UserTokenRepository;
import com.example.Ecommerce_DemoProject.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final BlacklistedTokenRepository blacklistedTokenRepository;
    private final UserTokenRepository userTokenRepository;

    public LoginResponseDto loginCustomer(LoginRequestDto request) {
        return login(request, "ROLE_CUSTOMER");
    }

    public LoginResponseDto loginSeller(LoginRequestDto request) {
        return login(request, "ROLE_SELLER");
    }

    public LoginResponseDto loginAdmin(LoginRequestDto request) {
        return login(request, "ROLE_ADMIN");
    }

    private LoginResponseDto login(LoginRequestDto request, String expectedRole) {

        User user = userRepository.findByEmailAndIsDeletedFalse(request.getEmail())
                .orElseThrow(() -> new InvalidEmailException("Email does not exist"));

        if (!user.isActive()) {
            throw new AccountNotActivatedException("Account is not activated");
        }

        if (user.isLocked()) {
            throw new AccountLockedException("Account is locked");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {

            int attempts = user.getInvalidAttemptCount() + 1;
            user.setInvalidAttemptCount(attempts);

            if (attempts >= 3) {
                user.setLocked(true);
            }

            userRepository.save(user);

            throw new InvalidPasswordException("Invalid password");
        }

        boolean hasRole = user.getRoles().stream()
                .anyMatch(role -> role.getAuthority().equals(expectedRole));

        if (!hasRole) {
            throw new UnauthorizedRoleException("User does not have permission for this login");
        }

        user.setInvalidAttemptCount(0);
        userRepository.save(user);

        String accessToken = jwtUtil.generateToken(user.getEmail(), user.getRoles());
        String refreshToken = jwtUtil.generateRefreshToken(user.getEmail());
        userTokenRepository.deleteByUserAndTokenType(user, TokenType.REFRESH);
        UserToken token = new UserToken();
        token.setToken(refreshToken);
        token.setUser(user);
        token.setExpiryDate(LocalDateTime.now().plusHours(24));
        token.setTokenType(TokenType.REFRESH);
        userTokenRepository.save(token);

        return new LoginResponseDto(accessToken,refreshToken);
    }

    public LoginResponseDto refreshToken(RefreshTokenRequestDto request) {

        if (!jwtUtil.validateToken(request.getRefreshToken())) {
            throw new InvalidRefreshToken("Invalid refresh token");
        }

        String email = jwtUtil.extractEmail(request.getRefreshToken());

        User user = userRepository.findByEmailAndIsDeletedFalse(email)
                .orElseThrow(() -> new InvalidEmailException("User not found"));

        String newAccessToken = jwtUtil.generateToken(user.getEmail(), user.getRoles());

        return new LoginResponseDto(newAccessToken, request.getRefreshToken());
    }


    public void logout(String token) throws TokenAlreadyLoggedOutException {

        if (token == null || !token.startsWith("Bearer ")) {
            throw new InvalidTokenException("Authorization token missing");
        }

        token = token.substring(7);

        if (blacklistedTokenRepository.existsByToken(token)) {
            throw new TokenAlreadyLoggedOutException("Token already logged out");
        }

        BlacklistedToken blacklistedToken = BlacklistedToken.builder()
                .token(token)
                .blacklistedAt(LocalDateTime.now())
                .build();

        blacklistedTokenRepository.save(blacklistedToken);
    }
}