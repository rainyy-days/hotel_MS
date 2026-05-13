package com.hotelms.service;

import com.hotelms.entity.Booking;
import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger LOGGER = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    @Value("${spring.mail.username:}")
    private String mailFrom;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendBookingConfirmation(Booking booking) {
        if (!mailEnabled) {
            LOGGER.info("Email disabled. Billing email skipped for booking {}", booking.getId());
            return;
        }

        long nights = Math.max(ChronoUnit.DAYS.between(booking.getCheckIn(), booking.getCheckOut()), 1);
        BigDecimal bookingAmount = booking.getRoom().getPrice();
        BigDecimal totalAmount = bookingAmount.multiply(BigDecimal.valueOf(nights));

        SimpleMailMessage message = new SimpleMailMessage();
        if (mailFrom != null && !mailFrom.isBlank()) {
            message.setFrom(mailFrom);
        }
        message.setTo(booking.getUser().getEmail());
        message.setSubject("Hotel booking bill");
        message.setText("""
                Booking ID: %d
                Hotel: %s
                Room Type: %s
                Check-in: %s
                Check-out: %s
                Nights: %d
                Booking Amount: %.2f
                Total You Owe This Hotel: %.2f
                """.formatted(
                booking.getId(),
                booking.getRoom().getHotel().getName(),
                booking.getRoom().getRoomType(),
                booking.getCheckIn(),
                booking.getCheckOut(),
                nights,
                bookingAmount,
                totalAmount
        ));

        try {
            mailSender.send(message);
            LOGGER.info("Billing email sent to {} for booking {}", booking.getUser().getEmail(), booking.getId());
        } catch (MailException ex) {
            LOGGER.error("Billing email failed for booking {}", booking.getId(), ex);
        }
    }
}
