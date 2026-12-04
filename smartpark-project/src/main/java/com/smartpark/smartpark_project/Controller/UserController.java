package com.smartpark.smartpark_project.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.smartpark.smartpark_project.dto.UpdateProfileRequest;
import com.smartpark.smartpark_project.dto.UserResponse;
import com.smartpark.smartpark_project.service.AuthService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class UserController {

	private final AuthService authService;

	@GetMapping("/me")
	public ResponseEntity<UserResponse> getMyProfile(Authentication authentication) {

		UserResponse response = authService.getMyProfile(authentication.getName());

		return ResponseEntity.ok(response);
	}

	@PatchMapping("/me")
	public ResponseEntity<UserResponse>
			updateMyProfile(@Valid @RequestBody UpdateProfileRequest request, Authentication authentication) {

		UserResponse response = authService.updateMyProfile(authentication.getName(),
				request);

		return ResponseEntity.ok(response);
	}

}
