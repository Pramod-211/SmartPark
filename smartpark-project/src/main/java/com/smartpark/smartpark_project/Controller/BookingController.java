package com.smartpark.smartpark_project.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.smartpark.smartpark_project.dto.BookingRequest;
import com.smartpark.smartpark_project.dto.BookingResponse;
import com.smartpark.smartpark_project.service.BookingService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/bookings")
@SecurityRequirement(name = "bearerAuth")
public class BookingController {
	
	
private final BookingService bookingService;

	
	
	@PostMapping
	public ResponseEntity<BookingResponse> createResponse(
			@Valid @RequestBody BookingRequest request, 
			                    Authentication authentication
			){
		
		BookingResponse response=bookingService.createBooking(request,authentication.getName());
		
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
		
	}
	
	@GetMapping
	public ResponseEntity<List<BookingResponse>> getMyBookings(
			Authentication authentication
			){
		
		List<BookingResponse> response=bookingService.getMybookings(authentication.getName());
		
		return ResponseEntity.ok(response);
	}
	@GetMapping("/{id}")
	public ResponseEntity<BookingResponse> getMyBooking(
			 @PathVariable long id, Authentication authentication
			){
		
		BookingResponse response=bookingService
									.getBooking(id, authentication.getName());
		
		return ResponseEntity.ok(response);
	}
	
	@PatchMapping("/{id}/cancel")
	public ResponseEntity<BookingResponse> cancleBooking(
			@PathVariable long id, Authentication authentication
			){
		
		BookingResponse response=bookingService.cancelBooking(id, authentication.getName());
		
		return ResponseEntity.ok(response);
		
	}
	@GetMapping("/owner")
	public ResponseEntity<List<BookingResponse>> getOwnerBookings(
	        Authentication authentication) {

	    List<BookingResponse> bookings =
	            bookingService.getOwnerBookings(
	                    authentication.getName()
	            );

	    return ResponseEntity.ok(bookings);
	}
	

	
	
}
