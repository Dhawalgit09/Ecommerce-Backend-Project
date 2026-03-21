package com.example.Ecommerce_DemoProject.scheduler;

import com.example.Ecommerce_DemoProject.repository.ProductVariationRepository;
import com.example.Ecommerce_DemoProject.repository.projection.SellerInventoryReminderProjection;
import com.example.Ecommerce_DemoProject.service.EmailService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@ConditionalOnProperty(
        name = "app.scheduler.inventory-reminder.enabled",
        havingValue = "true"
)
public class SellerInventoryReminderScheduler {

    private final ProductVariationRepository productVariationRepository;
    private final EmailService emailService;

    public SellerInventoryReminderScheduler(
            ProductVariationRepository productVariationRepository,
            EmailService emailService
    ) {
        this.productVariationRepository = productVariationRepository;
        this.emailService = emailService;
    }

    @Scheduled(
            cron = "${app.scheduler.inventory-reminder.cron:0 0 0 * * *}",
            zone = "${app.scheduler.inventory-reminder.zone:Asia/Kolkata}"
    )
    @Transactional(readOnly = true)
    public void sendDailyInventoryReminders() {

        List<SellerInventoryReminderProjection> rows =
                productVariationRepository.findSellerInventoryReminderRows();

        if (rows.isEmpty()) {
            return;
        }

        Map<String, SellerReminderPayload> remindersBySeller = new LinkedHashMap<>();

        for (SellerInventoryReminderProjection row : rows) {
            SellerReminderPayload payload = remindersBySeller.computeIfAbsent(
                    row.getSellerEmail(),
                    email -> new SellerReminderPayload(
                            row.getSellerFirstName(),
                            new ArrayList<>()
                    )
            );

            payload.items().add(new InventoryReminderEmailItem(
                    row.getProductName(),
                    row.getProductBrand(),
                    row.getQuantityAvailable(),
                    row.getPrice(),
                    row.getMetadata()
            ));
        }

        remindersBySeller.forEach((email, payload) ->
                emailService.sendSellerInventoryReminder(email, payload.sellerFirstName(), payload.items())
        );
    }

    private record SellerReminderPayload(
            String sellerFirstName,
            List<InventoryReminderEmailItem> items
    ) {
    }
}
