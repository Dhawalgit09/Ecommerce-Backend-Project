package com.example.Ecommerce_DemoProject.service.impl;

import com.example.Ecommerce_DemoProject.dto.auth.ForgotPasswordRequestDto;
import com.example.Ecommerce_DemoProject.dto.auth.LoginRequestDto;
import com.example.Ecommerce_DemoProject.dto.auth.LoginResponseDto;
import com.example.Ecommerce_DemoProject.dto.auth.RefreshTokenRequestDto;
import com.example.Ecommerce_DemoProject.dto.auth.ResetPasswordRequestDto;
import com.example.Ecommerce_DemoProject.entity.BlacklistedToken;
import com.example.Ecommerce_DemoProject.entity.User;
import com.example.Ecommerce_DemoProject.entity.UserToken;
import com.example.Ecommerce_DemoProject.enums.TokenType;
import com.example.Ecommerce_DemoProject.exception.*;
import com.example.Ecommerce_DemoProject.repository.BlacklistedTokenRepository;
import com.example.Ecommerce_DemoProject.repository.TokenRepository;
import com.example.Ecommerce_DemoProject.repository.UserRepository;
import com.example.Ecommerce_DemoProject.repository.UserTokenRepository;
import com.example.Ecommerce_DemoProject.security.JwtUtil;
import com.example.Ecommerce_DemoProject.service.AuthService;
import com.example.Ecommerce_DemoProject.service.EmailService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional(noRollbackFor = InvalidPasswordException.class)
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final BlacklistedTokenRepository blacklistedTokenRepository;
    private final UserTokenRepository userTokenRepository;
    private final TokenRepository tokenRepository;
    private final EmailService emailService;

    public AuthServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil,
            BlacklistedTokenRepository blacklistedTokenRepository,
            UserTokenRepository userTokenRepository,
            TokenRepository tokenRepository,
            EmailService emailService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.blacklistedTokenRepository = blacklistedTokenRepository;
        this.userTokenRepository = userTokenRepository;
        this.tokenRepository = tokenRepository;
        this.emailService = emailService;
    }

    @Override
    public LoginResponseDto loginCustomer(LoginRequestDto request) {
        return login(request, "ROLE_CUSTOMER");
    }

    @Override
    public LoginResponseDto loginSeller(LoginRequestDto request) {
        return login(request, "ROLE_SELLER");
    }

    @Override
    public LoginResponseDto loginAdmin(LoginRequestDto request) {
        return login(request, "ROLE_ADMIN");
    }

    private LoginResponseDto login(LoginRequestDto request, String expectedRole) {

        User user = userRepository.findByEmailAndIsDeletedFalse(request.getEmail())
                .orElseThrow(() -> new InvalidEmailException("Email does not exist"));

        boolean hasRole = user.getRoles().stream()
                .anyMatch(role -> role.getAuthority().equals(expectedRole));

        if (!hasRole) {
            throw new UnauthorizedRoleException("User does not have permission for this login");
        }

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
                user.setInvalidAttemptCount(0);
            }

            userRepository.save(user);

            throw new InvalidPasswordException("Invalid_password" + "    " + "Invalid attempt counts :" + "  " + attempts);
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

    @Override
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


    @Override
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

        String email = jwtUtil.extractEmail(token);

        User user = userRepository.findByEmailAndIsDeletedFalse(email)
                .orElseThrow(() -> new InvalidEmailException("User not found"));

        userTokenRepository.deleteByUserAndTokenType(user, TokenType.REFRESH);
    }

    @Override
    public void generateResetToken(ForgotPasswordRequestDto requestDto) {

        User user = userRepository.findByEmail(requestDto.getEmail())
                .orElseThrow(() ->
                        new EmailNotExistsException("User with this email does not exist"));

        if (!user.isActive()) {
            throw new AccountNotActivatedException("Account is not activated");
        }

        // 3️⃣ Delete previous reset tokens
        userTokenRepository.deleteByUserAndTokenType(user, TokenType.RESET);

        // 4️⃣ Generate token
        String token = UUID.randomUUID().toString();

        // 5️⃣ Save token
        UserToken userToken = new UserToken();
        userToken.setToken(token);
        userToken.setTokenType(TokenType.RESET);
        userToken.setUser(user);
        userToken.setExpiryDate(LocalDateTime.now().plusMinutes(15));
        userToken.setUsed(false);

        userTokenRepository.save(userToken);

        emailService.sendForgotPasswordEmail(user.getEmail(), token);

    }

    @Override
    public void resetPassword(ResetPasswordRequestDto requestDto) {

        if(!requestDto.getPassword().equals(requestDto.getConfirmPassword())){
            throw new PasswordMismatchException();
        }

        UserToken userToken = userTokenRepository.findByToken(requestDto.getToken());
        if (userToken == null) {
            throw new InvalidTokenException("Invalid reset password token");
        }
        if(userToken.getTokenType() != TokenType.RESET){
            throw new InvalidTokenException("Invalid token type");
        }

        if(userToken.isUsed()){
            throw new InvalidTokenException("Token already used");
        }

        if(userToken.getExpiryDate().isBefore(LocalDateTime.now())){

            userTokenRepository.delete(userToken);

            throw new TokenExpiredException("Reset password token has expired");
        }

        User user = userToken.getUser();

        user.setPassword(passwordEncoder.encode(requestDto.getPassword()));

        user.setInvalidAttemptCount(0);
        user.setLocked(false);

        userRepository.save(user);

        userTokenRepository.deleteByUserAndTokenType(user, TokenType.REFRESH);

        userTokenRepository.delete(userToken);

        emailService.sendPasswordResetSuccessEmail(user.getEmail());
    }
}
