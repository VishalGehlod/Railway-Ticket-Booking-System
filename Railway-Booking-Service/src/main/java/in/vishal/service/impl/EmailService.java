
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

    public void sendBookingConfirmationEmail(
            String toEmail,
            String passengerName,
            String pnr,
            String trainName,
            String source,
            String destination,
            String journeyDate,
            String departureTime,
            String arrivalTime,
            Integer seats,
            Double totalFare) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(toEmail);
        message.setSubject("Railway Ticket Booking Confirmed - " + pnr);

        message.setText(
                "Hello " + passengerName + ",\n\n" +
                "Your railway ticket has been successfully booked!\n\n" +
                "Booking Details:\n" +
                "PNR: " + pnr + "\n" +
                "Train: " + trainName + "\n" +
                "Route: " + source + " to " + destination + "\n" +
                "Journey Date: " + journeyDate + "\n" +
                "Departure: " + departureTime + "\n" +
                "Arrival: " + arrivalTime + "\n" +
                "Seats: " + seats + "\n" +
                "Total Fare: Rs. " + totalFare + "\n\n" +
                "Thank you for booking with us!\n\n" +
                "Regards,\nRailway Booking Team"
        );

        mailSender.send(message);
    }

    public void sendCancellationEmail(
            String toEmail,
            String passengerName,
            String pnr,
            String trainName,
            String journeyDate,
            Integer seats,
            Double totalFare) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(toEmail);
        message.setSubject("Railway Ticket Cancelled - " + pnr);

        message.setText(
                "Hello " + passengerName + ",\n\n" +
                "Your railway ticket has been successfully cancelled.\n\n" +
                "Cancellation Details:\n" +
                "PNR: " + pnr + "\n" +
                "Train: " + trainName + "\n" +
                "Journey Date: " + journeyDate + "\n" +
                "Seats: " + seats + "\n" +
                "Total Fare: Rs. " + totalFare + "\n" +
                "Status: CANCELLED\n\n" +
                "Thank you,\nRailway Booking Team"
        );

        mailSender.send(message);
    }
}
