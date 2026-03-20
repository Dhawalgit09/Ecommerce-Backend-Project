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
import com.example.Ecommerce_DemoProject.i18n.MessageResolver;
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
    private final MessageResolver messageResolver;

    public AuthServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil,
            BlacklistedTokenRepository blacklistedTokenRepository,
            UserTokenRepository userTokenRepository,
            TokenRepository tokenRepository,
            EmailService emailService,
            MessageResolver messageResolver
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.blacklistedTokenRepository = blacklistedTokenRepository;
        this.userTokenRepository = userTokenRepository;
        this.tokenRepository = tokenRepository;
        this.emailService = emailService;
        this.messageResolver = messageResolver;
    }

    @Override
    public LoginResponseDto login(LoginRequestDto request) {

        String normalizedEmail = request.getEmail().trim();
        User user = userRepository.findByEmailAndIsDeletedFalse(normalizedEmail)
                .orElseThrow(() -> new InvalidEmailException("exception.email.notExists"));

        if (!user.isActive()) {
            throw new AccountNotActivatedException("exception.account.notActivated");
        }
        if (user.isLocked()) {
            throw new AccountLockedException("exception.account.locked");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {

            int attempts = user.getInvalidAttemptCount() + 1;
            user.setInvalidAttemptCount(attempts);

            if (attempts >= 3) {
                user.setLocked(true);
                user.setInvalidAttemptCount(0);
            }

            userRepository.save(user);

            throw new InvalidPasswordException(
                    messageResolver.getMessage("exception.password.invalidAttempts", attempts)
            );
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

        return LoginResponseDto.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Override
    public LoginResponseDto refreshToken(RefreshTokenRequestDto request) {

        String refreshToken = request.getRefreshToken().trim();
        if (!jwtUtil.validateToken(refreshToken)) {
            throw new InvalidRefreshToken("exception.refreshToken.invalid");
        }
        String email = jwtUtil.extractEmail(refreshToken);
        User user = userRepository.findByEmailAndIsDeletedFalse(email)
                .orElseThrow(() -> new InvalidEmailException("exception.user.notFound.simple"));
        String newAccessToken = jwtUtil.generateToken(user.getEmail(), user.getRoles());

        return LoginResponseDto.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshToken)
                .build();
    }


    @Override
    public void logout(String token) throws TokenAlreadyLoggedOutException {

        if (token == null || !token.startsWith("Bearer ")) {
            throw new InvalidTokenException("exception.token.authorization.missing");
        }
        token = token.substring(7);
        if (blacklistedTokenRepository.existsByToken(token)) {
            throw new TokenAlreadyLoggedOutException("exception.token.alreadyLoggedOut");
        }

        BlacklistedToken blacklistedToken = BlacklistedToken.builder()
                .token(token)
                .blacklistedAt(LocalDateTime.now())
                .build();
        blacklistedTokenRepository.save(blacklistedToken);
        String email = jwtUtil.extractEmail(token);
        User user = userRepository.findByEmailAndIsDeletedFalse(email)
                .orElseThrow(() -> new InvalidEmailException("exception.user.notFound.simple"));

        userTokenRepository.deleteByUserAndTokenType(user, TokenType.REFRESH);
    }

    @Override
    public void generateResetToken(ForgotPasswordRequestDto requestDto) {

        String normalizedEmail = requestDto.getEmail().trim();
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() ->
                        new EmailNotExistsException("exception.email.userNotExists"));
        if (!user.isActive()) {
            throw new AccountNotActivatedException("exception.account.notActivated");
        }
        userTokenRepository.deleteByUserAndTokenType(user, TokenType.RESET);

        String token = UUID.randomUUID().toString();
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

        String password = requestDto.getPassword().trim();
        String confirmPassword = requestDto.getConfirmPassword().trim();
        String token = requestDto.getToken().trim();

        if(!password.equals(confirmPassword)){
            throw new PasswordMismatchException();
        }
        UserToken userToken = userTokenRepository.findByToken(token);
        if (userToken == null) {
            throw new InvalidTokenException("exception.resetToken.invalid");
        }
        if(userToken.getTokenType() != TokenType.RESET){
            throw new InvalidTokenException("exception.token.type.invalid");
        }
        if(userToken.isUsed()){
            throw new InvalidTokenException("exception.token.alreadyUsed");
        }
        if(userToken.getExpiryDate().isBefore(LocalDateTime.now())){
            userTokenRepository.delete(userToken);
            throw new TokenExpiredException("exception.resetToken.expired");
        }

        User user = userToken.getUser();
        user.setPassword(passwordEncoder.encode(password));
        user.setInvalidAttemptCount(0);
        user.setLocked(false);

        userRepository.save(user);
        userTokenRepository.deleteByUserAndTokenType(user, TokenType.REFRESH);
        userTokenRepository.delete(userToken);
        emailService.sendPasswordResetSuccessEmail(user.getEmail());
    }
}
