package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.dto.CustomerRegisterRequestDto;
import com.example.Ecommerce_DemoProject.entity.Role;
import com.example.Ecommerce_DemoProject.entity.User;
import com.example.Ecommerce_DemoProject.entity.UserToken;
import com.example.Ecommerce_DemoProject.enums.TokenType;
import com.example.Ecommerce_DemoProject.exception.EmailAlreadyExistsException;
import com.example.Ecommerce_DemoProject.exception.PasswordMismatchException;
import com.example.Ecommerce_DemoProject.exception.RoleNotFoundException;
import com.example.Ecommerce_DemoProject.repository.RoleRepository;
import com.example.Ecommerce_DemoProject.repository.UserRepository;
import com.example.Ecommerce_DemoProject.repository.UserTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class CustomerService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public void registerCustomer(CustomerRegisterRequestDto request) {

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new EmailAlreadyExistsException(request.getEmail());
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new PasswordMismatchException();
        }

        Role customerRole = roleRepository.findByAuthority("ROLE_CUSTOMER")
                .orElseThrow(() -> new RoleNotFoundException("ROLE_CUSTOMER"));

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setActive(false);
        user.setLocked(false);
        user.setRoles(Set.of(customerRole));

        userRepository.save(user);

        tokenRepository.deleteByUserAndTokenTypeAndIsUsedFalse(
                user,
                TokenType.ACTIVATION
        );

        // 5️⃣ Generate activation token
        String tokenValue = UUID.randomUUID().toString();

        UserToken token = new UserToken();
        token.setToken(tokenValue);
        token.setUser(user);
        token.setExpiryDate(LocalDateTime.now().plusHours(3));
        token.setTokenType(TokenType.ACTIVATION);
        token.setUsed(false);

        tokenRepository.save(token);

        // 6️⃣ Trigger async email (we add later)
        emailService.sendActivationEmail(user.getEmail(), tokenValue);
    }
}
