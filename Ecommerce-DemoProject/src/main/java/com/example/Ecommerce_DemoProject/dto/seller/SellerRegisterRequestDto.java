package com.example.Ecommerce_DemoProject.dto.seller;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SellerRegisterRequestDto {

    @Email(message = "{validation.email.invalid}")
    @NotBlank(message = "{validation.customer.email.required}")
    private String email;

    @NotBlank(message = "{validation.password.required}")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,15}$",
            message = "{validation.password.pattern}"
    )
    private String password;

    @NotBlank(message = "{validation.confirmPassword.required}")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,15}$",
            message = "{validation.password.pattern}"
    )
    private String confirmPassword;

    @NotBlank
    @Pattern(
            regexp = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[A-Z0-9]{3}$",
            message = "{validation.seller.gst.invalid}"
    )
    private String gst;

    @NotBlank(message = "{validation.seller.companyName.size}")
    @Size(min = 2, max = 100, message = "{validation.seller.companyName.size}")
    private String companyName;

    @NotBlank(message = "{validation.address.city.required}")
    private String city;

    @NotBlank(message = "{validation.address.state.required}")
    private String state;

    @NotBlank(message = "{validation.address.country.required}")
    private String country;

    @NotBlank(message = "{validation.address.line.required}")
    private String addressLine;

    @NotBlank(message = "{validation.address.zip.required}")
    private String zipCode;

    @NotBlank(message = "{validation.address.label.required}")
    private String label;

    @NotBlank
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "{validation.seller.phone.invalid}")
    private String companyContact;

    @NotBlank(message = "{validation.customer.firstName.required}")
    @Size(min = 2, max = 50, message = "{validation.seller.firstName.size}")
    private String firstName;

    private String middleName;

    @NotBlank(message = "{validation.customer.lastName.required}")
    @Size(min = 2, max = 50, message = "{validation.seller.lastName.size}")
    private String lastName;

}
