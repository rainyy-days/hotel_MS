package com.hotelms.dto;

import java.math.BigDecimal;

public class RoomResponse {

    private Long id;
    private Long hotelId;
    private String hotelName;
    private String roomType;
    private BigDecimal price;
    private int availableRooms;
    private boolean available;

    public RoomResponse(Long id, Long hotelId, String hotelName, String roomType, BigDecimal price,
                        int availableRooms, boolean available) {
        this.id = id;
        this.hotelId = hotelId;
        this.hotelName = hotelName;
        this.roomType = roomType;
        this.price = price;
        this.availableRooms = availableRooms;
        this.available = available;
    }

    public Long getId() {
        return id;
    }

    public Long getHotelId() {
        return hotelId;
    }

    public String getHotelName() {
        return hotelName;
    }

    public String getRoomType() {
        return roomType;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getAvailableRooms() {
        return availableRooms;
    }

    public boolean isAvailable() {
        return available;
    }
}

