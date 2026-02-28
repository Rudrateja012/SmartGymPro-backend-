package com.gym.service;

import com.gym.model.User;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendRetentionEmail(User user, int daysMissed) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("We Miss You, " + user.getFirstName() + "!");
        message.setText("Hi " + user.getFirstName() + ",\n\n" +
                "We noticed you haven't visited us in " + daysMissed + " days.\n\n" +
                "We're here to support your fitness journey! Your goals are waiting for you.\n\n" +
                "Login to check your progress and book your next session.\n\n" +
                "Best regards,\n" +
                "SmartGym Team");
        
        try {
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Failed to send email to " + user.getEmail() + ": " + e.getMessage());
        }
    }

    public void sendBulkRetentionEmails(List<User> users, int daysMissed) {
        for (User user : users) {
            sendRetentionEmail(user, daysMissed);
        }
    }
}
