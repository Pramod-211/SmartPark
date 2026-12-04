package com.smartpark.smartpark_project.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
		
		@NotBlank(message = "email is required")
		@Email(message="email format is wrong")
		String email,
		
		@NotBlank(message = "password is required")
		String password
		
		
		) {

}
