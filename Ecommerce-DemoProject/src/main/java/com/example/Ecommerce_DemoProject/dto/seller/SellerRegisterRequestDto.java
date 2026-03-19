package com.example.Ecommerce_DemoProject.dto.seller;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SellerRegisterRequestDto {

    @Email
    @NotBlank
    private String email;

    @NotBlank
    private String password;

    @NotBlank
    private String confirmPassword;

    @NotBlank
    @Pattern(
            regexp = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[A-Z0-9]{3}$",
            message = "{validation.seller.gst.invalid}"
    )
    private String gst;

    @NotBlank
    private String companyName;

    @NotBlank
    private String city;

    @NotBlank
    private String state;

    @NotBlank
    private String country;

    @NotBlank
    private String addressLine;

    @NotBlank
    private String zipCode;

    private String label;

    @NotBlank
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "{validation.seller.phone.invalid}")
    private String companyContact;

    @NotBlank
    private String firstName;

    private String middleName;

    @NotBlank
    private String lastName;

}
