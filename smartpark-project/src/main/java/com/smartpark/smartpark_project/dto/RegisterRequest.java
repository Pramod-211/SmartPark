package com.smartpark.smartpark_project.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
		
		@NotNull(message = "name is required")
		String name,
		
		@NotBlank(message="email is required")
		@Email(message="wrong email format")
		String email,
		
		@NotBlank(message = "password is required")
		@Size(min = 8, message="password must be minimum 8 characters")
		String password,
		
		@NotBlank(message = "Phone number is required")
		@Pattern(
			    regexp = "^[0-9]{10}$",
			    message = "Phone number must contain exactly 10 digits"
			)
		String phone
		
		) {

}
