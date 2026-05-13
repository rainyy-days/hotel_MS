package com.hotelms.service;

import com.hotelms.dto.RoomRequest;
import com.hotelms.dto.RoomResponse;
import com.hotelms.entity.Hotel;
import com.hotelms.entity.Room;
import com.hotelms.exception.ResourceNotFoundException;
import com.hotelms.repository.RoomRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final HotelService hotelService;

    public RoomService(RoomRepository roomRepository, HotelService hotelService) {
        this.roomRepository = roomRepository;
        this.hotelService = hotelService;
    }

    public RoomResponse create(RoomRequest request) {
        Hotel hotel = hotelService.getHotel(request.getHotelId());
        Room room = new Room(
                hotel,
                request.getRoomType(),
                request.getPrice(),
                request.getAvailableRooms(),
                request.isAvailable()
        );
        return toResponse(roomRepository.save(room));
    }

    @Transactional(readOnly = true)
    public List<RoomResponse> findByHotel(Long hotelId) {
        hotelService.getHotel(hotelId);
        return roomRepository.findByHotelId(hotelId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<RoomResponse> findByHotel(Long hotelId, Pageable pageable) {
        hotelService.getHotel(hotelId);
        return roomRepository.findByHotelId(hotelId, pageable).map(this::toResponse);
    }

    public RoomResponse update(Long id, RoomRequest request) {
        Room room = getRoom(id);
        Hotel hotel = hotelService.getHotel(request.getHotelId());
        room.setHotel(hotel);
        room.setRoomType(request.getRoomType());
        room.setPrice(request.getPrice());
        room.setAvailableRooms(request.getAvailableRooms());
        room.setAvailable(request.isAvailable());
        return toResponse(roomRepository.save(room));
    }

    public void delete(Long id) {
        if (!roomRepository.existsById(id)) {
            throw new ResourceNotFoundException("Room not found");
        }
        roomRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Room getRoom(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found"));
    }

    public RoomResponse toResponse(Room room) {
        return new RoomResponse(
                room.getId(),
                room.getHotel().getId(),
                room.getHotel().getName(),
                room.getRoomType(),
                room.getPrice(),
                room.getAvailableRooms(),
                room.isAvailable()
        );
    }
}
