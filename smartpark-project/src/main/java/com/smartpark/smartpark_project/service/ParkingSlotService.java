package com.smartpark.smartpark_project.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartpark.smartpark_project.dto.ParkingSlotRequest;
import com.smartpark.smartpark_project.dto.ParkingSlotResponse;
import com.smartpark.smartpark_project.entity.BookingStatus;
import com.smartpark.smartpark_project.entity.ParkingArea;
import com.smartpark.smartpark_project.entity.ParkingAreaStatus;
import com.smartpark.smartpark_project.entity.ParkingSlot;
import com.smartpark.smartpark_project.entity.SlotStatus;
import com.smartpark.smartpark_project.entity.User;
import com.smartpark.smartpark_project.exception.DuplicateResourceException;
import com.smartpark.smartpark_project.exception.InvalidBookingException;
import com.smartpark.smartpark_project.exception.ResourceNotFoundException;
import com.smartpark.smartpark_project.repository.BookingRepository;
import com.smartpark.smartpark_project.repository.ParkingAreaRepository;
import com.smartpark.smartpark_project.repository.ParkingSlotRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ParkingSlotService {

	private final ParkingSlotRepository parkingSlotRepository;
	private final ParkingAreaRepository parkingAreaRepository;

	private final BookingRepository bookingRepository;

	@Transactional
	public ParkingSlotResponse createSlot(Long parkingAreaId, ParkingSlotRequest request, String ownerEmail) {

		ParkingArea parkingArea = parkingAreaRepository.findById(parkingAreaId)
				.orElseThrow(() -> new ResourceNotFoundException("Parking area not found with id: " + parkingAreaId));

		User owner = parkingArea.getOwner();

		if (!owner.getEmail()
				.equals(ownerEmail)) {
			throw new ResourceNotFoundException("Parking area not found with id: " + parkingAreaId);
		}

		if (parkingSlotRepository.existsByParkingAreaAndSlotNumber(parkingArea,
				request.slotNumber())) {

			throw new DuplicateResourceException("Slot number already exists in this parking area");
		}

		ParkingSlot slot = ParkingSlot.builder()
				.slotNumber(request.slotNumber())
				.vehicleType(request.vehicleType())
				.floor(request.floor())
				.status(SlotStatus.AVAILABLE)
				.parkingArea(parkingArea)
				.build();

		ParkingSlot savedSlot = parkingSlotRepository.save(slot);

		return mapToResponse(savedSlot);
	}

	@Transactional(readOnly = true)
	public List<ParkingSlotResponse> getSlotsByParkingArea(Long parkingAreaId) {

		ParkingArea parkingArea = parkingAreaRepository.findById(parkingAreaId)
				.orElseThrow(() -> new ResourceNotFoundException("Parking area not found with id: " + parkingAreaId));

		return parkingSlotRepository.findByParkingArea(parkingArea)
				.stream()
				.map(this::mapToResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public List<ParkingSlotResponse> getAvailableSlots(Long parkingAreaId) {

		ParkingArea parkingArea = parkingAreaRepository.findById(parkingAreaId)
				.orElseThrow(() -> new ResourceNotFoundException("Parking area not found with id: " + parkingAreaId));
		
		if (parkingArea.getStatus() != ParkingAreaStatus.ACTIVE) {
			return List.of();
		}

		return parkingSlotRepository.findByParkingAreaAndStatus(parkingArea,
				SlotStatus.AVAILABLE)
				.stream()
				.map(this::mapToResponse)
				.toList();
	}

	@Transactional
	public List<ParkingSlotResponse>
			getAvailableSlots(Long parkingAreaId, LocalDateTime startTime, LocalDateTime endTime) {

		if (startTime == null || endTime == null || !endTime.isAfter(startTime)) {
			throw new InvalidBookingException("End time must be after start time");
		}

		ParkingArea parkingArea = parkingAreaRepository.findById(parkingAreaId)
				.orElseThrow(() -> new ResourceNotFoundException("Parking area not found with id: " + parkingAreaId));

		LocalDateTime now = LocalDateTime.now();

		List<BookingStatus> activeStatuses = List.of(BookingStatus.PENDING_PAYMENT,
				BookingStatus.CONFIRMED);

		List<ParkingSlot> availableSlots = parkingSlotRepository.findByParkingAreaAndStatus(parkingArea,
				SlotStatus.AVAILABLE);

		return availableSlots.stream()
				.filter(slot -> {
					// Expire overdue pending bookings for this slot.
					bookingRepository.expireOverdueBookingsForSlot(slot.getId(),
							BookingStatus.PENDING_PAYMENT,
							BookingStatus.EXPIRED,
							now);

					// Exclude slots with active overlapping bookings.
					return !bookingRepository.existsOverlappingBooking(slot,
							startTime,
							endTime,
							activeStatuses);
				})
				.map(this::mapToResponse)
				.toList();
	}

	private ParkingSlotResponse mapToResponse(ParkingSlot slot) {

		return new ParkingSlotResponse(slot.getId(),
				slot.getSlotNumber(),
				slot.getVehicleType()
						.name(),
				slot.getFloor(),
				slot.getStatus()
						.name(),
				slot.getParkingArea()
						.getId());
	}
}