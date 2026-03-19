package com.example.Ecommerce_DemoProject.service.impl;

import com.example.Ecommerce_DemoProject.dto.address.AddressUpdateRequestDto;
import com.example.Ecommerce_DemoProject.dto.address.CustomerAddressResponseDto;
import com.example.Ecommerce_DemoProject.dto.customer.CustomerProfileResponseDto;
import com.example.Ecommerce_DemoProject.dto.customer.CustomerRegisterRequestDto;
import com.example.Ecommerce_DemoProject.dto.customer.UpdateCustomerProfileRequestDto;
import com.example.Ecommerce_DemoProject.dto.auth.UpdatePasswordDto;
import com.example.Ecommerce_DemoProject.entity.*;
import com.example.Ecommerce_DemoProject.enums.TokenType;
import com.example.Ecommerce_DemoProject.exception.*;
import com.example.Ecommerce_DemoProject.repository.*;
import com.example.Ecommerce_DemoProject.service.CustomerService;
import com.example.Ecommerce_DemoProject.service.EmailService;
import com.example.Ecommerce_DemoProject.service.ImageStorageService;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserTokenRepository tokenRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final AddressRepository addressRepository;
    private final UserTokenRepository userTokenRepository;
    private final BlacklistedTokenRepository blacklistedTokenRepository;
    private final ImageStorageService imageStorageService;

    public CustomerServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserTokenRepository tokenRepository,
            CustomerRepository customerRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService,
            AddressRepository addressRepository,
            UserTokenRepository userTokenRepository,
            BlacklistedTokenRepository blacklistedTokenRepository,
            ImageStorageService imageStorageService
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.tokenRepository = tokenRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.addressRepository = addressRepository;
        this.userTokenRepository = userTokenRepository;
        this.blacklistedTokenRepository = blacklistedTokenRepository;
        this.imageStorageService = imageStorageService;
    }

    @Override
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


    @Override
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


    @Override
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


    @Override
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
        dto.setImage(imageStorageService.getUserImageUrl(user.getId()));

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

    @Override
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

    @Override
    @Transactional
    public List<String> updateCustomerProfile(
            String email,
            UpdateCustomerProfileRequestDto dto,
            MultipartFile image
    ) {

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
                (image == null || image.isEmpty()) &&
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

        if (image != null && !image.isEmpty()) {
            imageStorageService.saveUserImage(user.getId(), image);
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

    @Override
    @Transactional
    public void updatePassword(String email, UpdatePasswordDto dto, String accessToken) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (!user.isActive()) {
            throw new AccountNotActivatedException("User account is inactive");
        }

        if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPassword())) {
            throw new InvalidPasswordException("Current password is incorrect");
        }

        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new PasswordMismatchException();
        }

        if (passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new InvalidPasswordException("New password cannot be same as old password");
        }

        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setPasswordUpdateDate(LocalDateTime.now());

        userRepository.save(user);

        BlacklistedToken blacklistedToken = new BlacklistedToken();
        blacklistedToken.setToken(accessToken);
        blacklistedToken.setBlacklistedAt(LocalDateTime.now());

        blacklistedTokenRepository.save(blacklistedToken);

        userTokenRepository.deleteByUserAndTokenType(user, TokenType.REFRESH);

        emailService.sendPasswordUpdateEmail(user.getEmail());
    }

    @Override
    @Transactional
    public void addAddress(AddressUpdateRequestDto dto, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found"));

        Address address = new Address();

        address.setAddressLine(dto.getAddressLine().trim());
        address.setCity(dto.getCity().trim());
        address.setState(dto.getState().trim());
        address.setCountry(dto.getCountry().trim());
        address.setZipCode(dto.getZipCode());
        address.setLabel(dto.getLabel().trim());

        address.setUser(user);

        addressRepository.save(address);
    }

    @Override
    @Transactional
    public void deleteAddress(UUID addressId, Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new AddressNotFoundException("Address not found"));

        if (!address.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedActionException("You are not allowed to delete this address");
        }

        addressRepository.delete(address);
    }

    @Override
    @Transactional
    public void updateAddress(UUID addressId,
                              AddressUpdateRequestDto dto,
                              Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found"));

        Address address = addressRepository.findById(addressId)
                .orElseThrow(() ->
                        new AddressNotFoundException("Address not found"));

        if (!address.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedActionException("You are not allowed to update this address");
        }

        address.setAddressLine(dto.getAddressLine().trim());
        address.setCity(dto.getCity().trim());
        address.setState(dto.getState().trim());
        address.setCountry(dto.getCountry().trim());
        address.setZipCode(dto.getZipCode());
        address.setLabel(dto.getLabel());

        addressRepository.save(address);
    }
}
