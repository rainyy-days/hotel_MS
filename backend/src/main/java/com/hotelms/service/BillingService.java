package com.hotelms.service;

import com.hotelms.dto.BillingResponse;
import com.hotelms.entity.Billing;
import com.hotelms.entity.Booking;
import com.hotelms.exception.ForbiddenActionException;
import com.hotelms.exception.ResourceNotFoundException;
import com.hotelms.repository.BillingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BillingService {

    private final BillingRepository billingRepository;
    private final BookingService bookingService;

    public BillingService(BillingRepository billingRepository, BookingService bookingService) {
        this.billingRepository = billingRepository;
        this.bookingService = bookingService;
    }

    @Transactional(readOnly = true)
    public BillingResponse findByBooking(Long bookingId, String requesterEmail) {
        Booking booking = bookingService.getBooking(bookingId);
        if (!bookingService.canAccessBooking(booking, requesterEmail)) {
            throw new ForbiddenActionException("You cannot view this bill");
        }
        Billing billing = billingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Billing record not found"));
        return new BillingResponse(
                billing.getId(),
                billing.getBooking().getId(),
                billing.getAmount(),
                billing.getGeneratedAt()
        );
    }
}
