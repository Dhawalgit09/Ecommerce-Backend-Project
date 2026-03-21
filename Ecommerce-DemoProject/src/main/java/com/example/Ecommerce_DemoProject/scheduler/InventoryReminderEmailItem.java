package com.example.Ecommerce_DemoProject.scheduler;

public record InventoryReminderEmailItem(
        String productName,
        String productBrand,
        Integer quantityAvailable,
        Double price,
        String metadata
) {
}
