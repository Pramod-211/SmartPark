package com.smartpark.smartpark_project.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.smartpark.smartpark_project.entity.Booking;
import com.smartpark.smartpark_project.entity.BookingStatus;
import com.smartpark.smartpark_project.repository.BookingRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class BookingExpireScheduler {
	
	private final BookingRepository bookingRepository;
	
	@Scheduled(fixedRate = 60000)
	@Transactional
	public void expirePendingBookingss() {
		List<Booking> expiredBookings =bookingRepository
									.findByStatusAndPaymentExpiresAtBefore(
											BookingStatus.PENDING_PAYMENT,
											LocalDateTime.now());
		
		for(Booking booking: expiredBookings) {
			booking.setStatus(BookingStatus.EXPIRED);
		}
		bookingRepository.saveAll(expiredBookings);
	}

}
