package com.example.mcp;

import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

@Service
public class EmailToolService {

    private final JavaMailSender mailSender;

    public EmailToolService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public String sendEmail(Map<String, Object> arguments) {
        String to = Objects.toString(arguments.get("to"), "").trim();
        String subject = Objects.toString(arguments.get("subject"), "").trim();
        String body = Objects.toString(arguments.get("body"), "").trim();

        if (to.isBlank()) {
            throw new IllegalArgumentException("Email recipient 'to' is required.");
        }
        if (subject.isBlank()) {
            throw new IllegalArgumentException("Email 'subject' is required.");
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);

        try {
            mailSender.send(message);
            return "Email sent successfully to " + to;
        }
        catch (MailException ex) {
            throw new IllegalStateException("Failed to send email: " + ex.getMessage(), ex);
        }
    }
}
