package com.brokerx.authservice.adapters.out.services;

import com.brokerx.authservice.ports.out.NotificationPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class EmailNotificationAdapter implements NotificationPort {

    private final JavaMailSender mailSender;
    private final String frontendUrl;

    public EmailNotificationAdapter(
            JavaMailSender mailSender, @Value("${app.frontend-url}") String frontendUrl) {
        this.mailSender = mailSender;
        this.frontendUrl = frontendUrl;
    }

    @Async
    @Override
    public void sendVerificationEmail(String email, String verificationToken) {
        SimpleMailMessage message = new SimpleMailMessage();
        String link = frontendUrl + "/auth/verify-email?token=" + verificationToken;

        message.setTo(email);
        message.setSubject("Broker X - Email Verification");
        message.setText("Hello,\n\nPlease verify your email:\n" + link);

        mailSender.send(message);
    }
}
