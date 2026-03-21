package com.example.Ecommerce_DemoProject.service.impl;

import com.example.Ecommerce_DemoProject.dto.address.AddressUpdateRequestDto;
import com.example.Ecommerce_DemoProject.dto.auth.UpdatePasswordDto;
import com.example.Ecommerce_DemoProject.dto.seller.SellerProfileResponseDto;
import com.example.Ecommerce_DemoProject.dto.seller.SellerRegisterRequestDto;
import com.example.Ecommerce_DemoProject.dto.seller.SellerRegisterResponseDto;
import com.example.Ecommerce_DemoProject.dto.seller.UpdateSellerProfileRequestDto;
import com.example.Ecommerce_DemoProject.entity.*;
import com.example.Ecommerce_DemoProject.enums.TokenType;
import com.example.Ecommerce_DemoProject.exception.*;
import com.example.Ecommerce_DemoProject.i18n.MessageResolver;
import com.example.Ecommerce_DemoProject.repository.*;
import com.example.Ecommerce_DemoProject.service.EmailService;
import com.example.Ecommerce_DemoProject.service.ImageStorageService;
import com.example.Ecommerce_DemoProject.service.SellerService;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class SellerServiceImpl implements SellerService {

    private final UserRepository userRepository;
    private final SellerRepository sellerRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final AddressRepository addressRepository;
    private final BlacklistedTokenRepository blacklistedTokenRepository;
    private final UserTokenRepository userTokenRepository;
    private final ImageStorageService imageStorageService;
    private final MessageResolver messageResolver;

    public SellerServiceImpl(
            UserRepository userRepository,
            SellerRepository sellerRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService,
            AddressRepository addressRepository,
            BlacklistedTokenRepository blacklistedTokenRepository,
            UserTokenRepository userTokenRepository,
            ImageStorageService imageStorageService,
            MessageResolver messageResolver
    ) {
        this.userRepository = userRepository;
        this.sellerRepository = sellerRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.addressRepository = addressRepository;
        this.blacklistedTokenRepository = blacklistedTokenRepository;
        this.userTokenRepository = userTokenRepository;
        this.imageStorageService = imageStorageService;
        this.messageResolver = messageResolver;
    }

    @Override
    @Transactional
    public SellerRegisterResponseDto registerSeller(SellerRegisterRequestDto request) {

        String normalizedEmail = request.getEmail().trim();
        String normalizedGst = request.getGst().trim();
        String normalizedCompanyName = request.getCompanyName().trim();
        String normalizedCity = request.getCity().trim();
        String normalizedState = request.getState().trim();
        String normalizedCountry = request.getCountry().trim();
        String normalizedAddressLine = request.getAddressLine().trim();
        String normalizedZipCode = request.getZipCode().trim();
        String normalizedLabel = request.getLabel().trim();
        String normalizedCompanyContact = request.getCompanyContact().trim();
        String normalizedFirstName = request.getFirstName().trim();
        String normalizedMiddleName = request.getMiddleName() == null ? null : request.getMiddleName().trim();
        String normalizedLastName = request.getLastName().trim();

        if(!request.getPassword().equals(request.getConfirmPassword())) {
            throw new PasswordMismatchException();
        }
        if(userRepository.findByEmail(normalizedEmail).isPresent()) {
            throw new EmailAlreadyExistsException(normalizedEmail);
        }
        if (sellerRepository.findByGst(normalizedGst).isPresent()) {
            throw new GstAlreadyExistsException(normalizedGst);
        }
        if (sellerRepository.findByCompanyNameIgnoreCase(normalizedCompanyName).isPresent()) {
            throw new CompanyNameAlreadyExistsException(normalizedCompanyName);
        }

        Role role = roleRepository.findByAuthority("ROLE_SELLER")
                .orElseThrow(() -> new RoleNotFoundException("ROLE_SELLER"));

        User user = new User();

        user.setEmail(normalizedEmail);
        user.setFirstName(normalizedFirstName);
        user.setMiddleName(normalizedMiddleName);
        user.setLastName(normalizedLastName);
        user.setPhoneNumber(normalizedCompanyContact);
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        user.setActive(false);
        user.setDeleted(false);
        user.setExpired(false);
        user.setLocked(false);

        user.getRoles().add(role);

        userRepository.save(user);

        Seller seller = new Seller();
        seller.setUser(user);
        seller.setGst(normalizedGst);
        seller.setCompanyName(normalizedCompanyName);
        seller.setCompanyContact(normalizedCompanyContact);
        sellerRepository.save(seller);

        Address address = new Address();

        address.setCity(normalizedCity);
        address.setState(normalizedState);
        address.setCountry(normalizedCountry);
        address.setAddressLine(normalizedAddressLine);
        address.setZipCode(normalizedZipCode);
        address.setLabel(normalizedLabel);

        address.setUser(user);
        addressRepository.save(address);
        emailService.sendSellerRegistrationEmail(user.getEmail());

        return SellerRegisterResponseDto.builder()
                .message("Seller registered successfully. Waiting for admin approval.")
                .email(user.getEmail())
                .companyName(seller.getCompanyName())
                .build();
    }

    @Override
    public SellerProfileResponseDto getSellerProfile(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UserNotFoundException("exception.user.notFound.simple"));

        boolean hasRole = user.getRoles().stream()
                .anyMatch(role -> role.getAuthority().equals("ROLE_SELLER"));

        if (!hasRole) {
            throw new UnauthorizedRoleException("exception.role.unauthorized.login");
        }

        if (!user.isActive()) {
            throw new AccountNotActivatedException("exception.seller.notActivated");
        }

        Seller seller = sellerRepository.findById(user.getId())
                .orElseThrow(() -> new SellerNotFoundException("exception.seller.notFound"));

        SellerProfileResponseDto.SellerProfileResponseDtoBuilder builder = SellerProfileResponseDto.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .isActive(user.isActive())
                .image(imageStorageService.getUserImageUrl(user.getId()))
                .companyName(seller.getCompanyName())
                .companyContact(seller.getCompanyContact())
                .gst(seller.getGst());

        Optional<Address> addressOptional = addressRepository.findFirstByUserId(user.getId());

        if (addressOptional.isPresent()) {

            Address address = addressOptional.get();
            builder.addressId(address.getId())
                    .city(address.getCity())
                    .state(address.getState())
                    .country(address.getCountry())
                    .addressLine(address.getAddressLine())
                    .zipCode(address.getZipCode());
        }

        return builder.build();
    }

    @Override
    @Transactional
    public List<String> updateSellerProfile(
            String email,
            UpdateSellerProfileRequestDto dto,
            MultipartFile image
    ) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("exception.user.notFound.simple"));

        if (user.isDeleted()) {
            throw new UserAlreadyDeletedException("exception.user.deleted");
        }
        if (!user.isActive()) {
            throw new AccountNotActivatedException("exception.seller.notActivated");
        }
        Seller seller = sellerRepository.findByUserId(user.getId())
                .orElseThrow(() -> new SellerNotFoundException("exception.seller.notFound"));

        if (dto.getFirstName() == null &&
                dto.getLastName() == null &&
                dto.getCompanyName() == null &&
                dto.getCompanyContact() == null &&
                (image == null || image.isEmpty())) {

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
        if (dto.getCompanyName() != null) {
            seller.setCompanyName(dto.getCompanyName().trim());
            updatedFields.add("companyName");
        }
        if (dto.getCompanyContact() != null) {
            String normalizedCompanyContact = dto.getCompanyContact().trim();

            if (!normalizedCompanyContact.equals(seller.getCompanyContact()) &&
                    sellerRepository.existsByCompanyContact(normalizedCompanyContact)) {

                throw new CompanyContactAlreadyExistsException("exception.company.contactExists");
            }

            seller.setCompanyContact(normalizedCompanyContact);
            updatedFields.add("companyContact");
        }

        userRepository.save(user);
        sellerRepository.save(seller);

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
    public void updateAddress(UUID addressId,
                              AddressUpdateRequestDto dto,
                              Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("exception.user.notFound.simple"));

        if (user.isDeleted()) {
            throw new UserAlreadyDeletedException("exception.user.deleted");
        }

        if (!user.isActive()) {
            throw new AccountNotActivatedException("exception.seller.notActive");
        }

        sellerRepository.findByUserId(user.getId())
                .orElseThrow(() -> new SellerNotFoundException("exception.seller.notFound"));

        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new AddressNotFoundException("exception.address.notFound"));

        if (!address.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedActionException("exception.address.update.unauthorized");
        }

        address.setAddressLine(dto.getAddressLine().trim());
        address.setCity(dto.getCity().trim());
        address.setState(dto.getState().trim());
        address.setCountry(dto.getCountry().trim());
        address.setZipCode(dto.getZipCode().trim());
        address.setLabel(dto.getLabel().trim());

        addressRepository.save(address);
    }
}
