package com.hotelms.controller;

import com.hotelms.dto.RoomRequest;
import com.hotelms.dto.RoomResponse;
import com.hotelms.service.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
// import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Rooms", description = "Room types, prices, and hotel room availability")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @PostMapping({"/api/rooms", "/api/room"})
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create room", description = "Admin-only endpoint for adding a room type to a hotel.")
    public ResponseEntity<RoomResponse> create(@Valid @RequestBody RoomRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(roomService.create(request));
    }

    @PutMapping("/api/rooms/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update room", description = "Admin-only endpoint for updating room type, price, capacity, or availability.")
    public RoomResponse update(@PathVariable Long id, @Valid @RequestBody RoomRequest request) {
        return roomService.update(id, request);
    }

    @DeleteMapping("/api/rooms/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete room", description = "Admin-only endpoint for deleting a room.")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        roomService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/hotels/{hotelId}/rooms")
    @Operation(summary = "List hotel rooms", description = "Public paginated endpoint for viewing room types belonging to a hotel.")
    public Page<RoomResponse> findByHotel(
            @PathVariable Long hotelId,
            @ParameterObject @PageableDefault(size = 10, sort = "roomType", direction = Sort.Direction.ASC) Pageable pageable) {
        return roomService.findByHotel(hotelId, pageable);
    }
}
