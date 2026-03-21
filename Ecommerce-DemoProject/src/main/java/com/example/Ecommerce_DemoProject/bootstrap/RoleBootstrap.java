//package com.example.Ecommerce_DemoProject.bootstrap;
//
//import com.example.Ecommerce_DemoProject.entity.Role;
//import com.example.Ecommerce_DemoProject.repository.RoleRepository;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.core.annotation.Order;
//import org.springframework.stereotype.Component;
//
//@Component
//@Order(1)
//public class RoleBootstrap implements CommandLineRunner {
//
//    private static final Logger logger =
//            LoggerFactory.getLogger(RoleBootstrap.class);
//
//    private final RoleRepository roleRepository;
//
//    public RoleBootstrap(RoleRepository roleRepository) {
//        this.roleRepository = roleRepository;
//    }
//
//    @Override
//    public void run(String... args) throws Exception {
//        createRoleIfNotExists("ROLE_ADMIN");
//        createRoleIfNotExists("ROLE_SELLER");
//        createRoleIfNotExists("ROLE_CUSTOMER");
//    }
//
//    private void createRoleIfNotExists(String roleName) {
//        roleRepository.findByAuthority(roleName)
//                .orElseGet(() -> {
//                    Role role = new Role();
//                    role.setAuthority(roleName);
//                    logger.info("Creating role {}", roleName);
//                    return roleRepository.save(role);
//                });
//    }
//}
