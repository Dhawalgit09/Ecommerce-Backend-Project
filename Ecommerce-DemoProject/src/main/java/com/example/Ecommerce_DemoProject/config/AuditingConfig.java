package com.example.Ecommerce_DemoProject.config;

import com.example.Ecommerce_DemoProject.repository.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;
import java.util.UUID;

@Configuration
public class AuditingConfig {

    @Bean(name = "auditorAware")
    public AuditorAware<UUID> auditorAware(UserRepository userRepository) {
        return () -> Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .filter(Authentication::isAuthenticated)
                .filter(authentication -> !(authentication instanceof AnonymousAuthenticationToken))
                .map(Authentication::getName)
                .filter(name -> name != null && !name.isBlank())
                .filter(name -> !"anonymousUser".equalsIgnoreCase(name))
                .flatMap(userRepository::findByEmail)
                .map(user -> user.getId());
    }
}
