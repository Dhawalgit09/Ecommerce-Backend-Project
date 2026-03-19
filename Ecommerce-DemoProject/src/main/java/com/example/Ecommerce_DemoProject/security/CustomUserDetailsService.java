package com.example.Ecommerce_DemoProject.security;

import com.example.Ecommerce_DemoProject.entity.User;
import com.example.Ecommerce_DemoProject.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        return buildUserForAuthentication(user);
    }

    private UserDetails buildUserForAuthentication(User user) {

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                user.isActive(),               // enabled
                !user.isExpired(),             // accountNonExpired
                true,                          // credentialsNonExpired
                !user.isLocked(),              // accountNonLocked
                user.getRoles().stream()
                        .map(role ->
                                new SimpleGrantedAuthority(
                                        role.getAuthority()
                                )
                        )
                        .toList()
        );
    }
}
