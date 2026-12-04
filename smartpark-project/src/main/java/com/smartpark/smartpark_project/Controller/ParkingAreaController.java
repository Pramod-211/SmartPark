package com.smartpark.smartpark_project.Controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.smartpark.smartpark_project.dto.ParkingAreaRequest;
import com.smartpark.smartpark_project.dto.ParkingAreaResponse;
import com.smartpark.smartpark_project.service.ParkingAreaService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/parking-areas")
@RequiredArgsConstructor

public class ParkingAreaController {

	private final ParkingAreaService parkingAreaService;

	@PostMapping
	@SecurityRequirement(name = "bearerAuth")
	public ResponseEntity<ParkingAreaResponse>
			createParkingArea(@Valid @RequestBody ParkingAreaRequest request, Authentication authentication) {

		ParkingAreaResponse response = parkingAreaService.createParkingArea(request,
				authentication.getName());

		return ResponseEntity.status(HttpStatus.CREATED)
				.body(response);
	}

	@GetMapping
	public ResponseEntity<List<ParkingAreaResponse>> getAllParkingAreas() {

		return ResponseEntity.ok(parkingAreaService.getAllParkingAreas());
	}
	

	@GetMapping("/{id}")
	public ResponseEntity<ParkingAreaResponse> getParkingAreaById(@PathVariable Long id) {

		return ResponseEntity.ok(parkingAreaService.getParkingAreaById(id));
	}

	@GetMapping("/city/{city}")
	public ResponseEntity<List<ParkingAreaResponse>> getParkingAreasByCity(@PathVariable String city) {

		return ResponseEntity.ok(parkingAreaService.getParkingAreasByCity(city));
	}

	@GetMapping("/city/{city}/page")
	public ResponseEntity<Page<ParkingAreaResponse>> getParkingAreasByCityPaginated(
			@PathVariable String city,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@RequestParam(defaultValue = "pricePerHour") String sortBy,
			@RequestParam(defaultValue = "asc") String direction) {

		if (page < 0 || size < 1 || size > 100) {
			throw new IllegalArgumentException("Page must be non-negative and size must be between 1 and 100");
		}

		if (!sortBy.equals("pricePerHour") && !sortBy.equals("name") && !sortBy.equals("city")) {
			throw new IllegalArgumentException("Unsupported sort field");
		}

		Sort.Direction sortDirection;
		try {
			sortDirection = Sort.Direction.fromString(direction);
		} catch (IllegalArgumentException exception) {
			throw new IllegalArgumentException("Direction must be 'asc' or 'desc'");
		}

		Pageable pageable = PageRequest.of(page,
				size,
				Sort.by(sortDirection,
						sortBy));

		return ResponseEntity.ok(parkingAreaService.getParkingAreasByCity(city,
				pageable));
	}

	@GetMapping("/search/filter")
	public ResponseEntity<Page<ParkingAreaResponse>> searchParkingAreas(
			@RequestParam String city,
			@RequestParam BigDecimal minPrice,
			@RequestParam BigDecimal maxPrice,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@RequestParam(defaultValue = "pricePerHour") String sortBy,
			@RequestParam(defaultValue = "asc") String direction) {

		if (page < 0 || size < 1 || size > 100) {
			throw new IllegalArgumentException("Page must be non-negative and size must be between 1 and 100");
		}

		if (!List.of("pricePerHour",
				"name",
				"city")
				.contains(sortBy)) {
			throw new IllegalArgumentException("Unsupported sort field");
		}

		Sort.Direction sortDirection = Sort.Direction.fromString(direction);

		Pageable pageable = PageRequest.of(page,
				size,
				Sort.by(sortDirection,
						sortBy));

		return ResponseEntity.ok(parkingAreaService.searchParkingAreas(city,
				minPrice,
				maxPrice,
				pageable));
	}
	@GetMapping("/owner/mine")
	@PreAuthorize("hasRole('OWNER')")
	@SecurityRequirement(name = "bearerAuth")
	public ResponseEntity<List<ParkingAreaResponse>> getMyParkingAreas(
	        Authentication authentication) {

	    return ResponseEntity.ok(
	            parkingAreaService.getMyParkingAreas(authentication.getName()));
	}
	
	
	@PutMapping("/{id}")
	@PreAuthorize("hasRole('OWNER')")
	@SecurityRequirement(name = "bearerAuth")
	public ResponseEntity<ParkingAreaResponse> updateParkingArea(
	        @PathVariable Long id,
	        @Valid @RequestBody ParkingAreaRequest request,
	        Authentication authentication) {

	    return ResponseEntity.ok(
	            parkingAreaService.updateParkingArea(
	                    id,
	                    request,
	                    authentication.getName()));
	}

	@PatchMapping("/{id}/status")
	@PreAuthorize("hasRole('OWNER')")
	@SecurityRequirement(name = "bearerAuth")
	public ResponseEntity<ParkingAreaResponse> updateParkingAreaStatus(
	        @PathVariable Long id,
	        @RequestParam com.smartpark.smartpark_project.entity.ParkingAreaStatus status,
	        Authentication authentication) {

	    return ResponseEntity.ok(
	            parkingAreaService.updateParkingAreaStatus(
	                    id,
	                    status,
	                    authentication.getName()));
	}

}