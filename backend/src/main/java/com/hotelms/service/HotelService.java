package com.hotelms.service;

import com.hotelms.dto.HotelRequest;
import com.hotelms.dto.HotelResponse;
import com.hotelms.entity.Hotel;
import com.hotelms.exception.ResourceNotFoundException;
import com.hotelms.repository.HotelRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class HotelService {

    private final HotelRepository hotelRepository;

    public HotelService(HotelRepository hotelRepository) {
        this.hotelRepository = hotelRepository;
    }

    public HotelResponse create(HotelRequest request) {
        Hotel hotel = hotelRepository.save(new Hotel(request.getName(), request.getLocation()));
        return toResponse(hotel);
    }

    public List<HotelResponse> findAll() {
        return hotelRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public Page<HotelResponse> findAll(Pageable pageable) {
        return hotelRepository.findAll(pageable).map(this::toResponse);
    }

    public HotelResponse findById(Long id) {
        return toResponse(getHotel(id));
    }

    public HotelResponse update(Long id, HotelRequest request) {
        Hotel hotel = getHotel(id);
        hotel.setName(request.getName());
        hotel.setLocation(request.getLocation());
        return toResponse(hotelRepository.save(hotel));
    }

    public void delete(Long id) {
        if (!hotelRepository.existsById(id)) {
            throw new ResourceNotFoundException("Hotel not found");
        }
        hotelRepository.deleteById(id);
    }

    public Hotel getHotel(Long id) {
        return hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found"));
    }

    private HotelResponse toResponse(Hotel hotel) {
        return new HotelResponse(hotel.getId(), hotel.getName(), hotel.getLocation());
    }
}
