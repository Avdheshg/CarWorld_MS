package com.carworld.identity.service;

import com.carworld.identity.model.UserAccount;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class PasswordResetEmailService {
    private final JavaMailSender mailSender;
    private final String from;
    private final String publicBaseUrl;

    public PasswordResetEmailService(JavaMailSender mailSender,
                                     @Value("${identity.email.from}") String from,
                                     @Value("${identity.public-base-url}") String publicBaseUrl) {
        this.mailSender = mailSender;
        this.from = from;
        this.publicBaseUrl = publicBaseUrl;
    }

    public void sendResetLink(UserAccount user, String rawToken) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(user.email());
        message.setSubject("CarWorld password reset");
        message.setText("A password reset was requested for your CarWorld account.\n\n"
                + "Within 15 minutes, POST the token and your new password to "
                + publicBaseUrl + "/api/v1/auth/reset-password.\n\nReset token:\n"
                + rawToken + "\n\nIf you did not request this, ignore this email.");
        mailSender.send(message);
    }
}
