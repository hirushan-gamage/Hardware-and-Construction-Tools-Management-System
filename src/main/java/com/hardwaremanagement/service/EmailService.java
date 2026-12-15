package com.hardwaremanagement.service;

import com.hardwaremanagement.model.Product;
import com.hardwaremanagement.model.Sale;
import com.hardwaremanagement.model.Supplier;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.List;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${app.base-url}")
    private String baseUrl;

    public EmailService(JavaMailSender mailSender, TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    @Async
    public void sendPasswordResetEmail(String toEmail, String resetLink) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Password Reset - Thusha Hardware");
            message.setText("Hello,\n\nYou have requested a password reset. Click the link below to reset your password:\n\n"
                    + resetLink + "\n\nThis link will expire in 30 minutes.\n\n"
                    + "If you did not request this, please ignore this email.\n\n"
                    + "Regards,\nThusha Hardware");
            mailSender.send(message);
            log.info("Password reset email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send password reset email to {}: {}", toEmail, e.getMessage());
        }
    }

    @Async
    public void sendReceiptEmail(String toEmail, Sale sale) {
        try {
            Context context = new Context();
            context.setVariable("sale", sale);
            context.setVariable("baseUrl", baseUrl);

            String htmlContent = templateEngine.process("email/receipt", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setSubject("Your Receipt - " + sale.getReceiptNumber());
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("HTML Receipt email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send HTML receipt email to {}: {}", toEmail, e.getMessage());
        }
    }
    @Async
    public void sendDeliveryStatusEmail(com.hardwaremanagement.model.Delivery delivery) {
        String toEmail = delivery.getSale().getCustomerEmail();
        if (toEmail == null || toEmail.isBlank()) {
            log.warn("No customer email found for delivery id: {}. Skipping notification.", delivery.getId());
            return;
        }

        try {
            Context context = new Context();
            context.setVariable("delivery", delivery);
            context.setVariable("status", delivery.getStatus().name());
            context.setVariable("baseUrl", baseUrl);

            String htmlContent = templateEngine.process("email/delivery-status", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setSubject("Delivery Update - Order #" + delivery.getSale().getReceiptNumber() + " is " + delivery.getStatus());
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("Delivery status email ({}) sent to: {}", delivery.getStatus(), toEmail);
        } catch (Exception e) {
            log.error("Failed to send delivery status email to {}: {}", toEmail, e.getMessage());
        }
    }

    @Async
    public void sendSupplierReorderEmail(Supplier supplier, List<Product> lowStockProducts) {
        if (supplier.getEmail() == null || supplier.getEmail().isBlank()) {
            log.warn("Supplier {} has no email; skipping reorder notice", supplier.getName());
            return;
        }
        try {
            String greet = supplier.getContactPerson() != null && !supplier.getContactPerson().isBlank()
                    ? supplier.getContactPerson()
                    : supplier.getName();
            StringBuilder text = new StringBuilder();
            text.append("Dear ").append(greet).append(",\n\n");
            text.append("We are writing from Thusha Hardware regarding stock that has reached ")
                    .append("low levels and should be replenished.\n\n");
            text.append("Please arrange supply for the following items at your earliest convenience:\n\n");
            for (Product p : lowStockProducts) {
                text.append("- SKU ").append(p.getProductId()).append(" — ").append(p.getName())
                        .append(" | Current qty: ").append(p.getQuantity())
                        .append(" | Reorder threshold: ").append(p.getReorderLimit()).append("\n");
            }
            text.append("\nThank you,\nThusha Hardware — Procurement");

            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(supplier.getEmail());
            message.setSubject("Reorder request — low stock items (" + supplier.getName() + ")");
            message.setText(text.toString());
            mailSender.send(message);
            log.info("Supplier reorder email sent to {}", supplier.getEmail());
        } catch (Exception e) {
            log.error("Failed to send supplier reorder email: {}", e.getMessage());
        }
    }
}
