package com.hotelms.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BillingResponse {

    private Long id;
    private Long bookingId;
    private BigDecimal amount;
    private LocalDateTime generatedAt;

    public BillingResponse(Long id, Long bookingId, BigDecimal amount, LocalDateTime generatedAt) {
        this.id = id;
        this.bookingId = bookingId;
        this.amount = amount;
        this.generatedAt = generatedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }
}

