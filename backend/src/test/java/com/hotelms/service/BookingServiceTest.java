package com.hotelms.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hotelms.dto.BookingRequest;
import com.hotelms.dto.BookingResponse;
import com.hotelms.entity.Booking;
import com.hotelms.entity.BookingStatus;
import com.hotelms.entity.Hotel;
import com.hotelms.entity.Role;
import com.hotelms.entity.Room;
import com.hotelms.entity.User;
import com.hotelms.exception.BadRequestException;
import com.hotelms.repository.BookingRepository;
import com.hotelms.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private RoomService roomService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private BookingService bookingService;

    private User customer;
    private Room room;

    @BeforeEach
    void setUp() {
        customer = new User("Jane Customer", "jane@example.com", "secret", Role.CUSTOMER);
        customer.setId(1L);

        Hotel hotel = new Hotel("Kigali Grand", "Kigali");
        hotel.setId(10L);

        room = new Room(hotel, "Deluxe", BigDecimal.valueOf(120), 2, true);
        room.setId(20L);
    }

    @Test
    void createsBookingWhenCapacityIsAvailable() {
        BookingRequest request = bookingRequest(LocalDate.now().plusDays(1), LocalDate.now().plusDays(3));
        when(userRepository.findByEmail("jane@example.com")).thenReturn(Optional.of(customer));
        when(roomService.getRoom(20L)).thenReturn(room);
        when(bookingRepository.countOverlappingBookings(20L, request.getCheckIn(), request.getCheckOut(),
                BookingStatus.CONFIRMED)).thenReturn(1L);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> {
            Booking booking = invocation.getArgument(0);
            booking.setId(99L);
            return booking;
        });

        BookingResponse response = bookingService.createBooking(request, "jane@example.com");

        assertThat(response.getId()).isEqualTo(99L);
        assertThat(response.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(response.getHotelName()).isEqualTo("Kigali Grand");
        verify(emailService).sendBookingConfirmation(any(Booking.class));
    }

    @Test
    void rejectsBookingWhenSelectedDatesAreFull() {
        room.setAvailableRooms(1);
        BookingRequest request = bookingRequest(LocalDate.now().plusDays(1), LocalDate.now().plusDays(3));
        when(userRepository.findByEmail("jane@example.com")).thenReturn(Optional.of(customer));
        when(roomService.getRoom(20L)).thenReturn(room);
        when(bookingRepository.countOverlappingBookings(20L, request.getCheckIn(), request.getCheckOut(),
                BookingStatus.CONFIRMED)).thenReturn(1L);

        assertThatThrownBy(() -> bookingService.createBooking(request, "jane@example.com"))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Room is not available for the selected dates");

        verify(bookingRepository, never()).save(any(Booking.class));
        verify(emailService, never()).sendBookingConfirmation(any(Booking.class));
    }

    @Test
    void cancelsFutureBookingOwnedByCustomer() {
        Booking booking = booking(LocalDate.now().plusDays(2), LocalDate.now().plusDays(4));
        when(userRepository.findByEmail("jane@example.com")).thenReturn(Optional.of(customer));
        when(bookingRepository.findById(55L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BookingResponse response = bookingService.cancelBooking(55L, "jane@example.com");

        assertThat(response.getStatus()).isEqualTo(BookingStatus.CANCELLED);
        verify(bookingRepository).save(booking);
    }

    @Test
    void rejectsCancellationAfterBookingHasStarted() {
        Booking booking = booking(LocalDate.now(), LocalDate.now().plusDays(2));
        when(userRepository.findByEmail("jane@example.com")).thenReturn(Optional.of(customer));
        when(bookingRepository.findById(55L)).thenReturn(Optional.of(booking));

        assertThatThrownBy(() -> bookingService.cancelBooking(55L, "jane@example.com"))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Booking cannot be cancelled after it has started");

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    private BookingRequest bookingRequest(LocalDate checkIn, LocalDate checkOut) {
        BookingRequest request = new BookingRequest();
        request.setRoomId(20L);
        request.setCheckIn(checkIn);
        request.setCheckOut(checkOut);
        return request;
    }

    private Booking booking(LocalDate checkIn, LocalDate checkOut) {
        Booking booking = new Booking(customer, room, checkIn, checkOut, BookingStatus.CONFIRMED);
        booking.setId(55L);
        return booking;
    }
}

