package com.example.Ecommerce_DemoProject.dto.seller;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SellerProfileResponseDto {

    private UUID id;
    private String firstName;
    private String lastName;
    private Boolean isActive;

    private String companyName;
    private String companyContact;
    private String gst;
    private String image;

    private UUID addressId;
    private String city;
    private String state;
    private String country;
    private String addressLine;
    private String zipCode;
}
