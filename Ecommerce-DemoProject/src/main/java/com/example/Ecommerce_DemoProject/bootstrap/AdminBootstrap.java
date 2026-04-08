package com.example.Ecommerce_DemoProject.bootstrap;


import com.example.Ecommerce_DemoProject.entity.Role;
import com.example.Ecommerce_DemoProject.entity.User;
import com.example.Ecommerce_DemoProject.repository.RoleRepository;
import com.example.Ecommerce_DemoProject.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Order(2)
public class AdminBootstrap implements CommandLineRunner {

    private static final Logger logger =
            LoggerFactory.getLogger(AdminBootstrap.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;

    public AdminBootstrap(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.bootstrap.admin.email}") String adminEmail,
            @Value("${app.bootstrap.admin.password}") String adminPassword
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) throws Exception {

        if (userRepository.findByEmail(adminEmail).isPresent()) {
            logger.info("Default admin user already exists");
            return;
        }

        Role adminRole = roleRepository.findByAuthority("ROLE_ADMIN")
                .orElseThrow(() -> new RuntimeException("ROLE_ADMIN not found. Ensure RoleBootstrap runs first."));

        User admin = new User();
        admin.setEmail(adminEmail);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setFirstName("Super");
        admin.setLastName("Admin");
        admin.setPhoneNumber("8090056035");
        admin.setActive(true);
        admin.setDeleted(false);
        admin.setLocked(false);
        admin.setExpired(false);
        admin.setInvalidAttemptCount(0);

        admin.getRoles().add(adminRole);

        userRepository.save(admin);
        logger.info("Default admin user created");
    }
}
