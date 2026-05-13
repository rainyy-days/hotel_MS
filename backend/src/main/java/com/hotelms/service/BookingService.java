package com.hotelms.service;

import com.hotelms.dto.BookingRequest;
import com.hotelms.dto.BookingResponse;
import com.hotelms.entity.Booking;
import com.hotelms.entity.BookingStatus;
import com.hotelms.entity.Role;
import com.hotelms.entity.Room;
import com.hotelms.entity.User;
import com.hotelms.exception.BadRequestException;
import com.hotelms.exception.ForbiddenActionException;
import com.hotelms.exception.ResourceNotFoundException;
import com.hotelms.repository.BookingRepository;
import com.hotelms.repository.UserRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RoomService roomService;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public BookingService(BookingRepository bookingRepository, RoomService roomService,
                          UserRepository userRepository, EmailService emailService) {
        this.bookingRepository = bookingRepository;
        this.roomService = roomService;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    @Transactional
    public BookingResponse createBooking(BookingRequest request, String customerEmail) {
        validateDates(request.getCheckIn(), request.getCheckOut());
        User user = getUser(customerEmail);
        Room room = roomService.getRoom(request.getRoomId());

        if (!isRoomAvailable(room, request.getCheckIn(), request.getCheckOut())) {
            throw new BadRequestException("Room is not available for the selected dates");
        }

        Booking booking = new Booking(user, room, request.getCheckIn(), request.getCheckOut(), BookingStatus.CONFIRMED);
        Booking savedBooking = bookingRepository.save(booking);
        emailService.sendBookingConfirmation(savedBooking);
        return toResponse(savedBooking);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> findMyBookings(String customerEmail) {
        User user = getUser(customerEmail);
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<BookingResponse> findMyBookings(String customerEmail, Pageable pageable) {
        User user = getUser(customerEmail);
        return bookingRepository.findByUserId(user.getId(), pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> findAll() {
        return bookingRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<BookingResponse> findAll(Pageable pageable) {
        return bookingRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional
    public BookingResponse cancelBooking(Long bookingId, String requesterEmail) {
        User requester = getUser(requesterEmail);
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        boolean isOwner = booking.getUser().getId().equals(requester.getId());
        boolean isAdmin = requester.getRole() == Role.ADMIN;
        if (!isOwner && !isAdmin) {
            throw new ForbiddenActionException("You cannot cancel this booking");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BadRequestException("Booking is already cancelled");
        }

        if (!LocalDate.now().isBefore(booking.getCheckIn())) {
            throw new BadRequestException("Booking cannot be cancelled after it has started");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        return toResponse(bookingRepository.save(booking));
    }

    @Transactional(readOnly = true)
    public Booking getBooking(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
    }

    @Transactional(readOnly = true)
    public boolean canAccessBooking(Booking booking, String requesterEmail) {
        User requester = getUser(requesterEmail);
        return requester.getRole() == Role.ADMIN || booking.getUser().getId().equals(requester.getId());
    }

    private boolean isRoomAvailable(Room room, LocalDate checkIn, LocalDate checkOut) {
        if (!room.isAvailable()) {
            return false;
        }
        long overlappingBookings = bookingRepository.countOverlappingBookings(
                room.getId(),
                checkIn,
                checkOut,
                BookingStatus.CONFIRMED
        );
        return overlappingBookings < room.getAvailableRooms();
    }

    private void validateDates(LocalDate checkIn, LocalDate checkOut) {
        if (!checkOut.isAfter(checkIn)) {
            throw new BadRequestException("Check-out date must be after check-in date");
        }
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private BookingResponse toResponse(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getUser().getId(),
                booking.getUser().getName(),
                booking.getRoom().getId(),
                booking.getRoom().getHotel().getName(),
                booking.getRoom().getRoomType(),
                booking.getRoom().getPrice(),
                booking.getCheckIn(),
                booking.getCheckOut(),
                booking.getStatus(),
                booking.getCreatedAt()
        );
    }
}
