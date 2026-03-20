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
import com.example.Ecommerce_DemoProject.i18n.MessageResolver;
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
    private final MessageResolver messageResolver;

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
            ImageStorageService imageStorageService,
            MessageResolver messageResolver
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
        this.messageResolver = messageResolver;
    }

    @Override
    public void registerCustomer(CustomerRegisterRequestDto request) {

        String normalizedEmail = request.getEmail().trim();
        String normalizedPhoneNumber = request.getPhoneNumber().trim();
        String normalizedFirstName = request.getFirstName().trim();
        String normalizedLastName = request.getLastName().trim();

        if (userRepository.findByEmail(normalizedEmail).isPresent()) {
            throw new EmailAlreadyExistsException(normalizedEmail);
        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new PasswordMismatchException();
        }

        Role customerRole = roleRepository.findByAuthority("ROLE_CUSTOMER")
                .orElseThrow(() -> new RoleNotFoundException("ROLE_CUSTOMER"));

        User user = new User();
        user.setEmail(normalizedEmail);
        user.setPhoneNumber(normalizedPhoneNumber);
        user.setFirstName(normalizedFirstName);
        user.setLastName(normalizedLastName);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setActive(false);
        user.setLocked(false);
        user.setDeleted(false);
        user.setExpired(false);
        user.setRoles(Set.of(customerRole));
        userRepository.save(user);

        Customer customer = new Customer();
        customer.setUser(user);
        customer.setContact(normalizedPhoneNumber);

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

        String normalizedToken = token == null ? null : token.trim();

        if (normalizedToken == null || normalizedToken.isBlank()) {
            throw new InvalidActivationTokenException();
        }

        UserToken userToken = tokenRepository.findByToken(normalizedToken);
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

        String normalizedEmail = email.trim();
        User user = userRepository.findByEmail(normalizedEmail)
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
                        new UserNotFoundException("exception.user.notFound.simple"));

        boolean hasRole = user.getRoles().stream()
                .anyMatch(role -> role.getAuthority().equals("ROLE_CUSTOMER"));
        if (!hasRole) {
            throw new UnauthorizedRoleException("exception.role.unauthorized.login");
        }
        if (!user.isActive()) {
            throw new AccountNotActivatedException("exception.customer.notActivated");
        }
        Customer customer = customerRepository.findById(user.getId())
                .orElseThrow(() -> new CustomerNotFoundException("exception.customer.notFound"));

        List<Address> addresses = addressRepository.findByUserId(user.getId());

        List<CustomerAddressResponseDto> addressDtos = addresses.stream()
                .map(address -> {
                    return CustomerAddressResponseDto.builder()
                            .addressId(address.getId())
                            .city(address.getCity())
                            .state(address.getState())
                            .country(address.getCountry())
                            .addressLine(address.getAddressLine())
                            .zipCode(address.getZipCode())
                            .label(address.getLabel())
                            .build();
                }).toList();
        return CustomerProfileResponseDto.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .isActive(user.isActive())
                .contact(user.getPhoneNumber())
                .image(imageStorageService.getUserImageUrl(user.getId()))
                .addresses(addressDtos)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerAddressResponseDto> viewMyAddresses(Authentication authentication) {

        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("exception.user.notFound.simple"));
        if (!user.isActive()) {
            throw new AccountNotActivatedException("exception.customer.notActive");
        }
        Customer customer = customerRepository.findById(user.getId())
                .orElseThrow(() -> new CustomerNotFoundException("exception.customer.notFound"));
        List<Address> addresses = addressRepository.findByUserId(user.getId());

        List<CustomerAddressResponseDto> addressDtos = addresses.stream()
                .map(address -> {
                    return CustomerAddressResponseDto.builder()
                            .addressId(address.getId())
                            .city(address.getCity())
                            .state(address.getState())
                            .country(address.getCountry())
                            .addressLine(address.getAddressLine())
                            .zipCode(address.getZipCode())
                            .label(address.getLabel())
                            .build();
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
                .orElseThrow(() -> new UserNotFoundException("exception.user.notFound.simple"));
        if (user.isDeleted()) {
            throw new UserAlreadyDeletedException("exception.user.deleted");
        }
        if (!user.isActive()) {
            throw new AccountNotActivatedException("exception.customer.notActivated");
        }
        Customer customer = customerRepository.findById(user.getId())
                .orElseThrow(() -> new CustomerNotFoundException("exception.customer.notFound"));
        if (dto.getFirstName() == null &&
                dto.getLastName() == null &&
                (image == null || image.isEmpty()) &&
                dto.getContact() == null) {

            throw new NoFieldsToUpdateException("exception.profile.noFieldsToUpdate");
        }

        List<String> updatedFields = new ArrayList<>();

        if (dto.getFirstName() != null) {
            user.setFirstName(dto.getFirstName().trim());
            updatedFields.add("firstName");
        }
        if (dto.getLastName() != null) {
            user.setLastName(dto.getLastName().trim());
            updatedFields.add("lastName");
        }
        if (image != null && !image.isEmpty()) {
            imageStorageService.saveUserImage(user.getId(), image);
            updatedFields.add("image");
        }
        if (dto.getContact() != null) {
            String normalizedContact = dto.getContact().trim();

            if (!normalizedContact.equals(customer.getContact())
                    && customerRepository.existsByContact(normalizedContact)) {

                throw new ContactAlreadyExistsException("exception.contact.alreadyExists");
            }

            customer.setContact(normalizedContact);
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
                .orElseThrow(() -> new UserNotFoundException("exception.user.notFound.simple"));

        if (!user.isActive()) {
            throw new AccountNotActivatedException("exception.user.inactive");
        }

        String currentPassword = dto.getCurrentPassword().trim();
        String newPassword = dto.getPassword().trim();
        String confirmPassword = dto.getConfirmPassword().trim();

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new InvalidPasswordException("exception.password.current.incorrect");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new PasswordMismatchException();
        }
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new InvalidPasswordException("exception.password.sameAsOld");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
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
                        new UserNotFoundException("exception.user.notFound.simple"));

        if (user.isDeleted()) {
            throw new UserAlreadyDeletedException("exception.user.deleted");
        }
        if (!user.isActive()) {
            throw new AccountNotActivatedException("exception.customer.notActivated");
        }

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
                .orElseThrow(() -> new UserNotFoundException("exception.user.notFound.simple"));

        if (user.isDeleted()) {
            throw new UserAlreadyDeletedException("exception.user.deleted");
        }
        if (!user.isActive()) {
            throw new AccountNotActivatedException("exception.customer.notActivated");
        }
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new AddressNotFoundException("exception.address.notFound"));

        if (!address.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedActionException("exception.address.delete.unauthorized");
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
                        new UserNotFoundException("exception.user.notFound.simple"));

        if (user.isDeleted()) {
            throw new UserAlreadyDeletedException("exception.user.deleted");
        }
        if (!user.isActive()) {
            throw new AccountNotActivatedException("exception.customer.notActivated");
        }
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() ->
                        new AddressNotFoundException("exception.address.notFound"));

        if (!address.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedActionException("exception.address.update.unauthorized");
        }

        address.setAddressLine(dto.getAddressLine().trim());
        address.setCity(dto.getCity().trim());
        address.setState(dto.getState().trim());
        address.setCountry(dto.getCountry().trim());
        address.setZipCode(dto.getZipCode());
        address.setLabel(dto.getLabel().trim());

        addressRepository.save(address);
    }
}
