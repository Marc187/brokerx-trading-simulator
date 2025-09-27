package com.brokerx.ports.out;


public interface NotificationPort {
    void sendVerificationEmail(String email, String verificationToken);
}