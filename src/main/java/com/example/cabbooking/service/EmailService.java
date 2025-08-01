package com.example.cabbooking.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    @Autowired
    private JavaMailSender mailSender;

    public void sendPasswordResetEmail(String firstName, String to, String token) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("CabBooking Password Reset Request");
        // In a real app, you'd send a link to your frontend password reset page
        String emailContent = String.format(
                "Hey %s,\n\n" +
                        "To reset your password for CabBooking, please use the following token: %s\n\n" +
                        "If you don’t want to reset your password, you can ignore this message – someone probably typed in your username or email address by mistake.\n\n" +
                        "Thanks!",
                firstName,
                token
        );
        message.setText(emailContent);
        mailSender.send(message);
    }
}
