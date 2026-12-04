package com.smartpark.smartpark_project.dto;

public record LoginResponse(
		
		String token,
		Long userId,
		String name,
		String email,
		String role
		
		) {

}
