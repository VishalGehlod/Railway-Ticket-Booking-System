
package in.vishal.service.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendWelcomeEmail(String toEmail, String name) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(toEmail);
        message.setSubject("Welcome to Railway Booking System");

        message.setText(
            "Hello " + name + ",\n\n" +
            "Your Railway Booking account has been successfully created.\n\n" +
            "You can now search trains and book your tickets.\n\n" +
            "Thank you for joining us!\n\n" +
            "Regards,\n" +
            "Railway Booking Team"
        );

        mailSender.send(message);
    }
}
