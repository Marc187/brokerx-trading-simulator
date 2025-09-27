package com.brokerx.adapters.out;


import com.brokerx.ports.out.NotificationPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class EmailNotificationAdapter implements NotificationPort {

    private final JavaMailSender mailSender;
    private final String baseUrl;

    public EmailNotificationAdapter(JavaMailSender mailSender,
                                    @Value("${app.base-url}") String baseUrl) {
        this.mailSender = mailSender;
        this.baseUrl = baseUrl;
    }

    @Override
    public void sendVerificationEmail(String email, String verificationToken) {
        SimpleMailMessage message = new SimpleMailMessage();
        String link = baseUrl + "/verify-email?token=" + verificationToken;

        message.setTo(email);
        message.setSubject("Broker X - Email Verification");
        message.setText("Hello,\n\nPlease verify your email:\n" + link);

        mailSender.send(message);
    }
}