package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.dto.SellerProfileResponseDto;
import com.example.Ecommerce_DemoProject.dto.SellerRegisterRequestDto;
import com.example.Ecommerce_DemoProject.dto.SellerRegisterResponseDto;
import com.example.Ecommerce_DemoProject.entity.Address;
import com.example.Ecommerce_DemoProject.entity.Role;
import com.example.Ecommerce_DemoProject.entity.Seller;
import com.example.Ecommerce_DemoProject.entity.User;
import com.example.Ecommerce_DemoProject.exception.*;
import com.example.Ecommerce_DemoProject.repository.AddressRepository;
import com.example.Ecommerce_DemoProject.repository.RoleRepository;
import com.example.Ecommerce_DemoProject.repository.SellerRepository;
import com.example.Ecommerce_DemoProject.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SellerService {

    private final UserRepository userRepository;
    private final SellerRepository sellerRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final AddressRepository addressRepository;

    @Transactional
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
        sellerRepository.save(seller);

        Address address = new Address();

        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setCountry(request.getCountry());
        address.setAddressLine(request.getAddressLine());
        address.setZipCode(request.getZipCode());
        address.setLabel(request.getLabel());

        address.setUser(user);

        addressRepository.save(address);

        emailService.sendSellerRegistrationEmail(user.getEmail());

        return new SellerRegisterResponseDto(
                "Seller registered successfully. Waiting for admin approval.",
                user.getEmail(),
                seller.getCompanyName()
        );
    }

    public SellerProfileResponseDto getSellerProfile(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found"));

        boolean hasRole = user.getRoles().stream()
                .anyMatch(role -> role.getAuthority().equals("ROLE_SELLER"));

        if (!hasRole) {
            throw new UnauthorizedRoleException("User does not have permission for this login");
        }

        if (!user.isActive()) {
            throw new AccountNotActivatedException("Seller account is not activated");
        }

        Seller seller = sellerRepository.findById(user.getId())
                .orElseThrow(() -> new SellerNotFoundException("Seller not found"));

        SellerProfileResponseDto dto = new SellerProfileResponseDto();

        dto.setId(user.getId());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setIsActive(user.isActive());
        dto.setImage(user.getImage());

        dto.setCompanyName(seller.getCompanyName());
        dto.setCompanyContact(seller.getCompanyContact());
        dto.setGst(seller.getGst());


        Optional<Address> addressOptional = addressRepository.findFirstByUser(user);

        if (addressOptional.isPresent()) {

            Address address = addressOptional.get();

            dto.setCity(address.getCity());
            dto.setState(address.getState());
            dto.setCountry(address.getCountry());
            dto.setAddressLine(address.getAddressLine());
            dto.setZipCode(address.getZipCode());
        }

        return dto;
    }
}

