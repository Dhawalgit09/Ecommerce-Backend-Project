package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.dto.SellerRegisterRequestDto;
import com.example.Ecommerce_DemoProject.dto.SellerRegisterResponseDto;
import com.example.Ecommerce_DemoProject.entity.Role;
import com.example.Ecommerce_DemoProject.entity.Seller;
import com.example.Ecommerce_DemoProject.entity.User;
import com.example.Ecommerce_DemoProject.exception.*;
import com.example.Ecommerce_DemoProject.repository.RoleRepository;
import com.example.Ecommerce_DemoProject.repository.SellerRepository;
import com.example.Ecommerce_DemoProject.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SellerService {

    private final UserRepository userRepository;
    private final SellerRepository sellerRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public SellerRegisterResponseDto registerSeller(SellerRegisterRequestDto request) {

        if(!request.getPassword().equals(request.getConfirmPassword())) {
            throw new PasswordMismatchException();
        }

        if(userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new EmailAlreadyExistsException(request.getEmail());
        }

        if (sellerRepository.findByGst(request.getGst()).isPresent()) {
            throw new GstAlreadyExistsException(request.getGst());
        }

        if (sellerRepository.findByCompanyNameIgnoreCase(request.getCompanyName()).isPresent()) {
            throw new CompanyNameAlreadyExistsException(request.getCompanyName());
        }

        Role role = roleRepository.findByAuthority("ROLE_SELLER")
                .orElseThrow(() -> new RoleNotFoundException("ROLE_SELLER"));

        User user = new User();

        user.setEmail(request.getEmail());
        user.setFirstName(request.getFirstName());
        user.setMiddleName(request.getMiddleName());
        user.setLastName(request.getLastName());
        user.setPhoneNumber(request.getCompanyContact());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        user.setActive(false);
        user.setDeleted(false);
        user.setExpired(false);
        user.setLocked(false);

        user.getRoles().add(role);

        userRepository.save(user);

        Seller seller = new Seller();
        seller.setUser(user);
        seller.setGst(request.getGst());
        seller.setCompanyName(request.getCompanyName());
        seller.setCompanyContact(request.getCompanyContact());
        seller.setCompanyAddress(request.getCompanyAddress());

        sellerRepository.save(seller);

        emailService.sendSellerRegistrationEmail(user.getEmail());

        return new SellerRegisterResponseDto(
                "Seller registered successfully. Waiting for admin approval.",
                user.getEmail(),
                seller.getCompanyName()
        );
    }
}
