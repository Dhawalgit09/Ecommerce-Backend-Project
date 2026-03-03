package com.example.Ecommerce_DemoProject.bootstrap;


import com.example.Ecommerce_DemoProject.entity.Role;
import com.example.Ecommerce_DemoProject.entity.User;
import com.example.Ecommerce_DemoProject.repository.RoleRepository;
import com.example.Ecommerce_DemoProject.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminBootstrap implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {

        String adminEmail = "dhawalsrivastava2583@gmail.com";

        if (userRepository.findByEmail(adminEmail).isPresent()) {
            return;
        }

        Role adminRole = roleRepository.findByAuthority("ROLE_ADMIN")
                .orElseThrow(() -> new RuntimeException("ROLE_ADMIN not found. Ensure RoleBootstrap runs first."));

        User admin = new User();
        admin.setEmail(adminEmail);
        admin.setPassword(passwordEncoder.encode("Admin@123"));
        admin.setIsActive(true);
        admin.setIsDeleted(false);
        admin.setIsLocked(false);
        admin.setIsExpired(false);
        admin.setInvalidAttemptCount(0);

        admin.getRoles().add(adminRole);

        userRepository.save(admin);
    }
}
