package com.example.Ecommerce_DemoProject.controller;

import com.example.Ecommerce_DemoProject.dto.address.AddressUpdateRequestDto;
import com.example.Ecommerce_DemoProject.dto.auth.UpdatePasswordDto;
import com.example.Ecommerce_DemoProject.dto.common.ApiDataResponseDto;
import com.example.Ecommerce_DemoProject.dto.common.ApiResponseDto;
import com.example.Ecommerce_DemoProject.dto.seller.SellerProfileResponseDto;
import com.example.Ecommerce_DemoProject.dto.seller.SellerRegisterRequestDto;
import com.example.Ecommerce_DemoProject.dto.seller.SellerRegisterResponseDto;
import com.example.Ecommerce_DemoProject.dto.seller.UpdateSellerProfileRequestDto;
import com.example.Ecommerce_DemoProject.exception.InvalidTokenException;
import com.example.Ecommerce_DemoProject.i18n.MessageResolver;
import com.example.Ecommerce_DemoProject.service.SellerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/seller")
public class SellerController {

    private final SellerService sellerService;
    private final MessageResolver messageResolver;

    public SellerController(SellerService sellerService, MessageResolver messageResolver) {
        this.sellerService = sellerService;
        this.messageResolver = messageResolver;
    }

    @PostMapping("/register")
    public ResponseEntity<SellerRegisterResponseDto> registerSeller(
            @RequestBody @Valid SellerRegisterRequestDto request) {

        SellerRegisterResponseDto response = sellerService.registerSeller(request);

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('SELLER')")
    @GetMapping("/profile")
    public ResponseEntity<SellerProfileResponseDto> viewSellerProfile(
            Authentication authentication
    ) {

        SellerProfileResponseDto response =
                sellerService.getSellerProfile(authentication.getName());

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('SELLER')")
    @PatchMapping(value = "/update-profile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiDataResponseDto> updateProfile(
            @Valid @RequestPart("data") UpdateSellerProfileRequestDto requestDto,
            @RequestPart(value = "image", required = false) MultipartFile image,
            Authentication authentication
    ) {

        String email = authentication.getName();

        List<String> updatedFields = sellerService.updateSellerProfile(email, requestDto, image);

        return ResponseEntity.ok(
                ApiDataResponseDto.builder()
                        .message(messageResolver.getMessage("success.profile.update"))
                        .data(updatedFields)
                        .status(200)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    @PreAuthorize("hasRole('SELLER')")
    @PutMapping("/update-password")
    public ResponseEntity<ApiResponseDto> updatePassword(
            @Valid @RequestBody UpdatePasswordDto dto,
            Authentication authentication, HttpServletRequest request
    ) {
        String authorizationHeader = request.getHeader("Authorization");

        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new InvalidTokenException("exception.token.authorization.missing");
        }

        String token = authorizationHeader.substring(7);
        sellerService.updatePassword(authentication.getName(), dto,token);

        return ResponseEntity.ok(
                ApiResponseDto.builder()
                        .message(messageResolver.getMessage("success.password.update"))
                        .status(200)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    @PutMapping("/address/{addressId}")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponseDto> updateAddress(
            @PathVariable UUID addressId,
            @Valid @RequestBody AddressUpdateRequestDto dto,
            Authentication authentication) {

        sellerService.updateAddress(addressId, dto, authentication);
        System.out.println("Entered Controller");
        return ResponseEntity.ok(
                ApiResponseDto.builder()
                        .message(messageResolver.getMessage("success.address.update"))
                        .status(200)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

}
