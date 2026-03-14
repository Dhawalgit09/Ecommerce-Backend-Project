package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.dto.CustomerAddressResponseDto;
import com.example.Ecommerce_DemoProject.dto.CustomerProfileResponseDto;
import com.example.Ecommerce_DemoProject.dto.CustomerRegisterRequestDto;
import com.example.Ecommerce_DemoProject.dto.UpdateCustomerProfileRequestDto;
import com.example.Ecommerce_DemoProject.entity.*;
import com.example.Ecommerce_DemoProject.enums.TokenType;
import com.example.Ecommerce_DemoProject.exception.*;
import com.example.Ecommerce_DemoProject.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class CustomerService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserTokenRepository tokenRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final AddressRepository addressRepository;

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
        user.setDeleted(false);
        user.setExpired(false);
        user.setRoles(Set.of(customerRole));

        userRepository.save(user);

        Customer customer = new Customer();
        customer.setUser(user);
        customer.setContact(request.getPhoneNumber());

        customerRepository.save(customer);

        tokenRepository.deleteByUserAndTokenTypeAndIsUsedFalse(
                user,
                TokenType.ACTIVATION
        );

        String tokenValue = UUID.randomUUID().toString();

        UserToken token = new UserToken();
        token.setToken(tokenValue);
        token.setUser(user);
        token.setExpiryDate(LocalDateTime.now().plusHours(3));
        token.setTokenType(TokenType.ACTIVATION);
        token.setUsed(false);

        tokenRepository.save(token);

        emailService.sendActivationEmail(user.getEmail(), tokenValue);
    }


    public void activateCustomer(String token) {

        UserToken userToken = tokenRepository.findByToken(token);

        if(userToken == null) {
            throw new InvalidActivationTokenException();
        }

        if(userToken.getExpiryDate().isBefore(LocalDateTime.now())) {

            User user = userToken.getUser();

            tokenRepository.delete(userToken);

            UserToken newToken = generateNewToken(user);

            emailService.sendActivationEmail(user.getEmail(), newToken.getToken());
            tokenRepository.save(newToken);
            throw new ActivationTokenExpiredException();
        }

        User user = userToken.getUser();
        user.setActive(true);

        userRepository.save(user);

        tokenRepository.delete(userToken);
    }


    private UserToken generateNewToken(User user) {

        String tokenValue = UUID.randomUUID().toString();

        UserToken newToken = new UserToken();
        newToken.setToken(tokenValue);
        newToken.setUser(user);
        newToken.setExpiryDate(LocalDateTime.now().plusHours(3));
        newToken.setTokenType(TokenType.ACTIVATION);
        newToken.setUsed(false);

        return tokenRepository.save(newToken);
    }


    public void resendActivationLink(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email));

        if (user.isActive()) {
            throw new AccountAlreadyActivatedException();
        }

        tokenRepository.deleteByUserAndTokenTypeAndIsUsedFalse(
                user,
                TokenType.ACTIVATION
        );

        UserToken newToken = generateNewToken(user);

        emailService.sendActivationEmail(user.getEmail(), newToken.getToken());
    }


    public CustomerProfileResponseDto getCustomerProfile(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found"));

        boolean hasRole = user.getRoles().stream()
                .anyMatch(role -> role.getAuthority().equals("ROLE_CUSTOMER"));

        if (!hasRole) {
            throw new UnauthorizedRoleException("User does not have permission for this login");
        }

        if (!user.isActive()) {
            throw new AccountNotActivatedException("Customer account is not activated");
        }

        Customer customer = customerRepository.findById(user.getId())
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found"));

        CustomerProfileResponseDto dto = new CustomerProfileResponseDto();

        dto.setId(user.getId());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setIsActive(user.isActive());
        dto.setContact(user.getPhoneNumber());
        dto.setImage(user.getImage());

        List<Address> addresses = addressRepository.findByUser(user);

        List<CustomerAddressResponseDto> addressDtos = addresses.stream()
                .map(address -> {

                    CustomerAddressResponseDto addressDto = new CustomerAddressResponseDto();

                    addressDto.setAddressId(address.getId());
                    addressDto.setCity(address.getCity());
                    addressDto.setState(address.getState());
                    addressDto.setCountry(address.getCountry());
                    addressDto.setAddressLine(address.getAddressLine());
                    addressDto.setZipCode(address.getZipCode());
                    addressDto.setLabel(address.getLabel());

                    return addressDto;

                }).toList();

        dto.setAddresses(addressDtos);

        return dto;
    }

    @Transactional(readOnly = true)
    public List<CustomerAddressResponseDto> viewMyAddresses(Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (!user.isActive()) {
            throw new AccountNotActivatedException("Customer account is not active");
        }

        Customer customer = customerRepository.findById(user.getId())
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found"));

        List<Address> addresses = addressRepository.findByUser(user);

        List<CustomerAddressResponseDto> addressDtos = addresses.stream()
                .map(address -> {

                    CustomerAddressResponseDto addressDto = new CustomerAddressResponseDto();

                    addressDto.setAddressId(address.getId());
                    addressDto.setCity(address.getCity());
                    addressDto.setState(address.getState());
                    addressDto.setCountry(address.getCountry());
                    addressDto.setAddressLine(address.getAddressLine());
                    addressDto.setZipCode(address.getZipCode());
                    addressDto.setLabel(address.getLabel());

                    return addressDto;

                }).toList();

        return addressDtos;
    }

    @Transactional
    public List<String> updateCustomerProfile(String email, UpdateCustomerProfileRequestDto dto) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (user.isDeleted()) {
            throw new UserAlreadyDeletedException("User account is deleted");
        }

        if (!user.isActive()) {
            throw new AccountNotActivatedException("Customer account is not activated");
        }

        Customer customer = customerRepository.findById(user.getId())
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found"));

        if (dto.getFirstName() == null &&
                dto.getLastName() == null &&
                dto.getImage() == null &&
                dto.getContact() == null) {

            throw new NoFieldsToUpdateException("At least one field must be provided to update the profile");
        }

        List<String> updatedFields = new ArrayList<>();

        if (dto.getFirstName() != null) {
            user.setFirstName(dto.getFirstName());
            updatedFields.add("firstName");
        }

        if (dto.getLastName() != null) {
            user.setLastName(dto.getLastName());
            updatedFields.add("lastName");
        }

        if (dto.getImage() != null) {
            user.setImage(dto.getImage());
            updatedFields.add("image");
        }

        if (dto.getContact() != null) {

            if (!dto.getContact().equals(customer.getContact())
                    && customerRepository.existsByContact(dto.getContact())) {

                throw new ContactAlreadyExistsException("Contact already exists");
            }

            customer.setContact(dto.getContact());
            updatedFields.add("contact");
        }

        userRepository.save(user);
        customerRepository.save(customer);

        return updatedFields;
    }
}
