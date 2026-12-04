package com.smartpark.smartpark_project.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartpark.smartpark_project.dto.BookingRequest;
import com.smartpark.smartpark_project.dto.BookingResponse;
import com.smartpark.smartpark_project.entity.Booking;
import com.smartpark.smartpark_project.entity.BookingStatus;
import com.smartpark.smartpark_project.entity.ParkingArea;
import com.smartpark.smartpark_project.entity.ParkingAreaStatus;
import com.smartpark.smartpark_project.entity.ParkingSlot;
import com.smartpark.smartpark_project.entity.User;
import com.smartpark.smartpark_project.exception.DuplicateResourceException;
import com.smartpark.smartpark_project.exception.InvalidBookingException;
import com.smartpark.smartpark_project.exception.ResourceNotFoundException;
import com.smartpark.smartpark_project.repository.BookingRepository;
import com.smartpark.smartpark_project.repository.ParkingSlotRepository;
import com.smartpark.smartpark_project.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookingService {

	private final UserRepository userRepository;
	private final BookingRepository bookingRepository;
	private final ParkingSlotRepository prakingsSlotRepository;

	@Transactional
	public BookingResponse createBooking(BookingRequest request, String userEmail) {

		// 1. Find authenticated User
		User user = userRepository.findByEmail(userEmail)
				.orElseThrow(() -> new ResourceNotFoundException("user not found"));

		// 2. Find parking Slot
		ParkingSlot slot = prakingsSlotRepository.findByIdForUpdate(request.slotId())
				.orElseThrow(
						() -> new ResourceNotFoundException("Parking slot not found with the id " + request.slotId()));

		// 3. Validate time
		if (!request.endTime()
				.isAfter(request.startTime())) {
			throw new InvalidBookingException("End time must be after start time");
		}

		// 4.Get Parking Area
		ParkingArea parkingArea = slot.getParkingArea();

		if (parkingArea.getStatus() != ParkingAreaStatus.ACTIVE) {
		    throw new InvalidBookingException(
		            "Parking area is currently unavailable");
		}

		// 6. Check parking Parking Operating hours
		LocalTime bookingStartTime = request.startTime()
				.toLocalTime();
		LocalTime bookingEndTime = request.endTime()
				.toLocalTime();

		if (bookingStartTime.isBefore(parkingArea.getOpeningTime())
				|| bookingEndTime.isAfter(parkingArea.getClosingTime())) {
			throw new InvalidBookingException("Booking time is outside Parking Area Operatinal hours");
		}

		// 7. Check Overlapping Bookings
		List<BookingStatus> activeStatuses = List.of(BookingStatus.PENDING_PAYMENT,
				BookingStatus.CONFIRMED);

		bookingRepository.expireOverdueBookingsForSlot(slot.getId(),
				BookingStatus.PENDING_PAYMENT,
				BookingStatus.EXPIRED,
				LocalDateTime.now());

		boolean overlaping = bookingRepository.existsOverlappingBooking(slot,
				request.startTime(),
				request.endTime(),
				activeStatuses);

		if (overlaping) {
			throw new DuplicateResourceException("parking slot is already booked for the selected slot time");
		}

		// 8. Calculate Amount
		BigDecimal totalAmount = calculateAmount(request.startTime(),
				request.endTime(),
				parkingArea.getPricePerHour());
		// 9. Generate Booking Reference
		String bookingReference = "SP-" + UUID.randomUUID()
				.toString()
				.substring(0,
						8)
				.toUpperCase();

		// set payment deadline for this booking
		LocalDateTime paymentExpiresAt = LocalDateTime.now()
				.plusMinutes(1);

		// 10. Create Booking
		Booking booking = Booking.builder()
				.user(user)
				.slot(slot)
				.startTime(request.startTime())
				.endTime(request.endTime())
				.status(BookingStatus.PENDING_PAYMENT)
				.totalAmount(totalAmount)
				.bookingReference(bookingReference)
				.paymentExpiresAt(paymentExpiresAt)
				.build();

		Booking savedBooking = bookingRepository.save(booking);

		return mapToResponse(savedBooking);

	}

	
	private BookingResponse mapToResponse(Booking booking) {
	    ParkingArea parkingArea = booking.getSlot().getParkingArea();

	    return new BookingResponse(
	            booking.getId(),
	            booking.getBookingReference(),
	            booking.getUser().getId(),
	            booking.getSlot().getId(),
	            booking.getSlot().getSlotNumber(),
	            parkingArea.getId(),
	            parkingArea.getName(),
	            parkingArea.getAddress(),
	            booking.getStartTime(),
	            booking.getEndTime(),
	            booking.getStatus().name(),
	            booking.getTotalAmount(),
	            booking.getCreatedAt()
	    );
	}
	

	private BigDecimal calculateAmount(LocalDateTime startTime, LocalDateTime endTime, BigDecimal pricePerHour) {

		Long minutes = Duration.between(startTime,
				endTime)
				.toMinutes();

		BigDecimal hours = BigDecimal.valueOf(minutes)
				.divide(BigDecimal.valueOf(60),
						2,
						RoundingMode.CEILING);
		return pricePerHour.multiply(hours)
				.setScale(2,
						RoundingMode.HALF_UP);

	}

	@Transactional(readOnly = true)
	public List<BookingResponse> getMybookings(String userMail) {

		User user = userRepository.findByEmail(userMail)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));

		return bookingRepository.findByUserOrderByCreatedAtDesc(user)
				.stream()
				.map(this::mapToResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public BookingResponse getBooking(Long bookingId, String userEmail) {

		User user = userRepository.findByEmail(userEmail)
				.orElseThrow(() -> new ResourceNotFoundException("User not Found"));

		Booking booking = bookingRepository.findByIdAndUser(bookingId,
				user)
				.orElseThrow(() -> new ResourceNotFoundException("Booking Not Found"));

		return mapToResponse(booking);

	}

	@Transactional
	public BookingResponse cancelBooking(Long bookingId, String userEmail) {
		User user = userRepository.findByEmail(userEmail)
				.orElseThrow(() -> new ResourceNotFoundException("User not Found"));

		Booking booking = bookingRepository.findByIdAndUser(bookingId,
				user)
				.orElseThrow(() -> new ResourceNotFoundException("Booking Not Found"));

		if (booking.getStatus() == BookingStatus.CANCELLED) {
			throw new InvalidBookingException("Booking is already cancled");
		}

		if (booking.getStatus() == BookingStatus.EXPIRED) {
			throw new InvalidBookingException("Expired Booking cannot be Cancled");
		}

		booking.setStatus(BookingStatus.CANCELLED);

		Booking savedBooking = bookingRepository.save(booking);

		return mapToResponse(savedBooking);

	}

	@Transactional(readOnly = true)
	public List<BookingResponse> getOwnerBookings(String userEmail) {
		User owner = userRepository.findByEmail(userEmail)
				.orElseThrow(() -> new ResourceNotFoundException("Owner not Found"));

		return bookingRepository.findByParkingAreaOwnerOrderByCreatedAtDesc(owner)
				.stream()
				.map(this::mapToResponse)
				.toList();

	}

}
