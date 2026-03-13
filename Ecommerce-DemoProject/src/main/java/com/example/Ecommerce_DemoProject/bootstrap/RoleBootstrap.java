package com.example.Ecommerce_DemoProject.bootstrap;

import com.example.Ecommerce_DemoProject.entity.Role;
import com.example.Ecommerce_DemoProject.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Order(1)
public class RoleBootstrap implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;
    @Override
    public void run(String... args) throws Exception {
        createRoleIfNotExists("ROLE_ADMIN");
        createRoleIfNotExists("ROLE_SELLER");
        createRoleIfNotExists("ROLE_CUSTOMER");
    }

    private void createRoleIfNotExists(String roleName) {
        roleRepository.findByAuthority(roleName)
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setAuthority(roleName);
                    return roleRepository.save(role);
                });
    }
}
