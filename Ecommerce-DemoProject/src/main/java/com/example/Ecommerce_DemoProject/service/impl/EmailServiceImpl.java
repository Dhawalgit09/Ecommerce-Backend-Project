package com.example.Ecommerce_DemoProject.service.impl;

import com.example.Ecommerce_DemoProject.exception.EmailSendException;
import com.example.Ecommerce_DemoProject.i18n.MessageResolver;
import com.example.Ecommerce_DemoProject.scheduler.InventoryReminderEmailItem;
import com.example.Ecommerce_DemoProject.service.EmailService;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final MessageResolver messageResolver;
    private final String fromAddress;
    private final String adminNotificationAddress;

    public EmailServiceImpl(
            JavaMailSender mailSender,
            MessageResolver messageResolver,
            @Value("${app.mail.from}") String fromAddress,
            @Value("${app.mail.admin-notifications}") String adminNotificationAddress
    ) {
        this.mailSender = mailSender;
        this.messageResolver = messageResolver;
        this.fromAddress = fromAddress;
        this.adminNotificationAddress = adminNotificationAddress;
    }

    @Override
    @Async
    public void sendActivationEmail(String toEmail, String token) {

        String activationLink =
                "http://localhost:8080/customer/activate?token=" + token;

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromAddress);
        message.setTo(toEmail);
        message.setSubject(messageResolver.getMessage("email.activation.subject"));
        message.setText(messageResolver.getMessage("email.activation.body", activationLink));

        mailSender.send(message);
    }

    @Override
    @Async
    public void sendSellerRegistrationEmail(String email) {

        try {

            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom(fromAddress);
            message.setTo(email);
            message.setSubject(messageResolver.getMessage("email.sellerRegistration.subject"));
            message.setText(messageResolver.getMessage("email.sellerRegistration.body"));

            mailSender.send(message);

        } catch (Exception e) {
            throw new EmailSendException("exception.email.send.sellerRegistration");
        }
    }

    @Override
    @Async
    public void sendForgotPasswordEmail(String toEmail, String token) {

        try {

            String resetLink =
                    "http://localhost:8080/auth/reset-password?token=" + token;

            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom(fromAddress);
            message.setTo(toEmail);
            message.setSubject(messageResolver.getMessage("email.forgotPassword.subject"));
            message.setText(messageResolver.getMessage("email.forgotPassword.body", resetLink));

            mailSender.send(message);

        } catch (Exception e) {
            throw new EmailSendException("exception.email.send.forgotPassword");
        }
    }

    @Override
    @Async
    public void sendPasswordResetSuccessEmail(String email){

        try {

            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom(fromAddress);
            message.setTo(email);
            message.setSubject(messageResolver.getMessage("email.passwordResetSuccess.subject"));
            message.setText(messageResolver.getMessage("email.passwordResetSuccess.body"));

            mailSender.send(message);

        } catch (Exception e) {
            throw new EmailSendException("exception.email.send.passwordResetSuccess");
        }
    }

    @Override
    @Async
    public void sendCustomerActivationEmail(String email) {

        try {

            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom(fromAddress);
            message.setTo(email);
            message.setSubject(messageResolver.getMessage("email.customerActivated.subject"));
            message.setText(messageResolver.getMessage("email.customerActivated.body"));

            mailSender.send(message);

        } catch (Exception e) {
            throw new EmailSendException("exception.email.send.customerActivated");
        }
    }

    @Override
    @Async
    public void sendCustomerDeactivationEmail(String email) {

        try {

            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom(fromAddress);
            message.setTo(email);
            message.setSubject(messageResolver.getMessage("email.customerDeactivated.subject"));
            message.setText(messageResolver.getMessage("email.customerDeactivated.body"));

            mailSender.send(message);

        } catch (Exception e) {
            throw new EmailSendException("exception.email.send.customerDeactivated");
        }
    }

    @Override
    @Async
    public void sendSellerActivationEmail(String email) {

        try {

            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom(fromAddress);
            message.setTo(email);
            message.setSubject(messageResolver.getMessage("email.sellerActivated.subject"));
            message.setText(messageResolver.getMessage("email.sellerActivated.body"));

            mailSender.send(message);

        } catch (Exception e) {
            throw new EmailSendException("exception.email.send.sellerActivated");
        }
    }

    @Override
    @Async
    public void sendSellerDeactivationEmail(String email) {

        try {

            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom(fromAddress);
            message.setTo(email);
            message.setSubject(messageResolver.getMessage("email.sellerDeactivated.subject"));
            message.setText(messageResolver.getMessage("email.sellerDeactivated.body"));

            mailSender.send(message);

        } catch (Exception e) {
            throw new EmailSendException("exception.email.send.sellerDeactivated");
        }
    }

    @Override
    @Async
    public void sendPasswordUpdateEmail(String email) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromAddress);
        message.setTo(email);
        message.setSubject(messageResolver.getMessage("email.passwordUpdated.subject"));
        message.setText(messageResolver.getMessage("email.passwordUpdated.body"));

        mailSender.send(message);
    }

    @Override
    @Async
    public void sendProductCreationEmailToAdmin(String productName, String sellerEmail) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromAddress);
        message.setTo(adminNotificationAddress);
        message.setSubject(messageResolver.getMessage("email.productCreated.subject"));
        message.setText(messageResolver.getMessage("email.productCreated.body", productName, sellerEmail));

        mailSender.send(message);
    }

    @Override
    @Async
    public void sendProductActivatedEmail(String email, String productName) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(email);
            message.setSubject(messageResolver.getMessage("email.productActivated.subject"));
            message.setText(messageResolver.getMessage("email.productActivated.body", productName));
            mailSender.send(message);
        } catch (Exception e) {
            throw new EmailSendException("exception.email.send.productActivated");
        }
    }

    @Override
    @Async
    public void sendProductDeactivatedEmail(String email, String productName) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(email);
            message.setSubject(messageResolver.getMessage("email.productDeactivated.subject"));
            message.setText(messageResolver.getMessage("email.productDeactivated.body", productName));
            mailSender.send(message);
        } catch (Exception e) {
            throw new EmailSendException("exception.email.send.productDeactivated");
        }
    }

    @Override
    @Async
    public void sendSellerInventoryReminder(
            String email,
            String sellerName,
            List<InventoryReminderEmailItem> items
    ) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(email);
            message.setSubject(messageResolver.getMessage("email.inventoryReminder.subject"));
            message.setText(buildInventoryReminderBody(sellerName, items));
            mailSender.send(message);
        } catch (Exception e) {
            throw new EmailSendException("exception.email.send.inventoryReminder");
        }
    }

    private String buildInventoryReminderBody(
            String sellerName,
            List<InventoryReminderEmailItem> items
    ) {
        String resolvedSellerName =
                sellerName == null || sellerName.isBlank() ? "Seller" : sellerName.trim();

        StringBuilder body = new StringBuilder();
        body.append(messageResolver.getMessage("email.inventoryReminder.greeting", resolvedSellerName))
                .append("\n\n")
                .append(messageResolver.getMessage("email.inventoryReminder.intro"))
                .append("\n\n");

        for (InventoryReminderEmailItem item : items) {
            body.append("- ")
                    .append(item.productName());

            if (item.productBrand() != null && !item.productBrand().isBlank()) {
                body.append(" (").append(item.productBrand().trim()).append(")");
            }

            body.append("\n")
                    .append("  ")
                    .append(messageResolver.getMessage("email.inventoryReminder.quantityLabel"))
                    .append(": ")
                    .append(item.quantityAvailable())
                    .append("\n")
                    .append("  ")
                    .append(messageResolver.getMessage("email.inventoryReminder.priceLabel"))
                    .append(": ")
                    .append(String.format(Locale.US, "%.2f", item.price()));

            if (item.metadata() != null && !item.metadata().isBlank()) {
                body.append("\n")
                        .append("  ")
                        .append(messageResolver.getMessage("email.inventoryReminder.metadataLabel"))
                        .append(": ")
                        .append(item.metadata());
            }

            body.append("\n\n");
        }

        body.append(messageResolver.getMessage("email.inventoryReminder.footer"));
        return body.toString();
    }

}
