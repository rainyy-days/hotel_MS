package com.hotelms.dto;

import com.hotelms.entity.BookingStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class BookingResponse {

    private Long id;
    private Long userId;
    private String customerName;
    private Long roomId;
    private String hotelName;
    private String roomType;
    private BigDecimal roomPrice;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private BookingStatus status;
    private LocalDateTime createdAt;

    public BookingResponse(Long id, Long userId, String customerName, Long roomId, String hotelName, String roomType,
                           BigDecimal roomPrice, LocalDate checkIn, LocalDate checkOut, BookingStatus status,
                           LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.customerName = customerName;
        this.roomId = roomId;
        this.hotelName = hotelName;
        this.roomType = roomType;
        this.roomPrice = roomPrice;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Long getRoomId() {
        return roomId;
    }

    public String getHotelName() {
        return hotelName;
    }

    public String getRoomType() {
        return roomType;
    }

    public BigDecimal getRoomPrice() {
        return roomPrice;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}

