package com.example.Ecommerce_DemoProject.repository.projection;

import java.util.UUID;

public interface SellerInventoryReminderProjection {

    String getSellerEmail();

    String getSellerFirstName();

    UUID getProductId();

    String getProductName();

    String getProductBrand();

    UUID getVariationId();

    Integer getQuantityAvailable();

    Double getPrice();

    String getMetadata();
}
