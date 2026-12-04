package com.smartpark.smartpark_project.Controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.smartpark.smartpark_project.dto.ParkingSlotRequest;
import com.smartpark.smartpark_project.dto.ParkingSlotResponse;
import com.smartpark.smartpark_project.service.ParkingSlotService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/parking-areas/{parkingAreaId}/slots")
@RequiredArgsConstructor

public class ParkingSlotController {

	private final ParkingSlotService parkingSlotService;

	@PostMapping
	@SecurityRequirement(name = "bearerAuth")
	public ResponseEntity<ParkingSlotResponse> createSlot(
			@PathVariable Long parkingAreaId,
			@Valid @RequestBody ParkingSlotRequest request,
			Authentication authentication) {

		ParkingSlotResponse response = parkingSlotService.createSlot(parkingAreaId,
				request,
				authentication.getName());

		return ResponseEntity.status(HttpStatus.CREATED)
				.body(response);
	}

	@GetMapping
	public ResponseEntity<List<ParkingSlotResponse>> getSlots(@PathVariable Long parkingAreaId) {

		return ResponseEntity.ok(parkingSlotService.getSlotsByParkingArea(parkingAreaId));
	}

//	@GetMapping("/available")
//	public ResponseEntity<List<ParkingSlotResponse>> getAvailableSlots(@PathVariable Long parkingAreaId) {
//
//		return ResponseEntity.ok(parkingSlotService.getAvailableSlots(parkingAreaId));
//	}

	@GetMapping("/available")
	public ResponseEntity<List<ParkingSlotResponse>> getAvailableSlots(
			@PathVariable Long parkingAreaId,
			@RequestParam LocalDateTime startTime,
			@RequestParam LocalDateTime endTime) {

		return ResponseEntity.ok(parkingSlotService.getAvailableSlots(parkingAreaId,
				startTime,
				endTime));
	}

}