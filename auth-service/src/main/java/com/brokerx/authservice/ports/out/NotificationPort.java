package com.brokerx.authservice.ports.out;

public interface NotificationPort {
    void sendVerificationEmail(String email, String verificationToken);
}
