package com.hotelms.repository;

import com.hotelms.entity.Booking;
import com.hotelms.entity.BookingStatus;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Booking> findAllByOrderByCreatedAtDesc();

    Page<Booking> findByUserId(Long userId, Pageable pageable);

    @Query("""
            select count(b)
            from Booking b
            where b.room.id = :roomId
              and b.status = :status
              and :checkIn < b.checkOut
              and :checkOut > b.checkIn
            """)
    long countOverlappingBookings(
            @Param("roomId") Long roomId,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut,
            @Param("status") BookingStatus status
    );
}
