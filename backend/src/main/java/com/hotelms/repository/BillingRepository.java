package com.hotelms.repository;

import com.hotelms.entity.Billing;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BillingRepository extends JpaRepository<Billing, Long> {
    Optional<Billing> findByBookingId(Long bookingId);
}

