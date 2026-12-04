package com.smartpark.smartpark_project.dto;

import java.time.LocalDateTime;

public record ErrorResponse(
		int StatusCode,
		String message,
		LocalDateTime timeStamp
		
		) {

}
