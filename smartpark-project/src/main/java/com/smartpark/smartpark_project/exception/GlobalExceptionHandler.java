package com.smartpark.smartpark_project.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.smartpark.smartpark_project.dto.ErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(EmailAlreadyExistException.class)
	public ResponseEntity<ErrorResponse> handleEmailAlreadyExist(EmailAlreadyExistException exception) {

		ErrorResponse error = new ErrorResponse(HttpStatus.CONFLICT.value(),
				exception.getMessage(),
				LocalDateTime.now());

		return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(error);

	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException exception) {

		String message = exception.getBindingResult()
				.getFieldErrors()
				.stream()
				.map(error -> error.getField() + ": " + error.getDefaultMessage())
				.findFirst()
				.orElse("Validation failed");

		ErrorResponse error = new ErrorResponse(HttpStatus.BAD_REQUEST.value(), message, LocalDateTime.now());

		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
				.body(error);
	}

	@ExceptionHandler(InvalidCredentialsException.class)
	public ResponseEntity<ErrorResponse> handleInvalidCredentials(InvalidCredentialsException exception) {

		ErrorResponse error = new ErrorResponse(HttpStatus.UNAUTHORIZED.value(),
				exception.getMessage(),
				LocalDateTime.now());

		return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(error);

	}

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleResourceNotFound(ResourceNotFoundException exception) {

		ErrorResponse error = new ErrorResponse(HttpStatus.NOT_FOUND.value(),
				exception.getMessage(),
				LocalDateTime.now());

		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(error);
	}

	@ExceptionHandler(DuplicateResourceException.class)
	public ResponseEntity<ErrorResponse> handleDuplicateResource(DuplicateResourceException exception) {

		ErrorResponse error = new ErrorResponse(HttpStatus.CONFLICT.value(),
				exception.getMessage(),
				LocalDateTime.now());

		return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(error);
	}

	@ExceptionHandler(InvalidBookingException.class)
	public ResponseEntity<ErrorResponse> handleInvalidBooking(InvalidBookingException exception) {

		ErrorResponse error = new ErrorResponse(HttpStatus.CONFLICT.value(),
				exception.getMessage(),
				LocalDateTime.now());
		return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(error);

	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleUnexpectedException(Exception exception) {

		ErrorResponse error = new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(),
				"An unexpected error occurred.",
				LocalDateTime.now());

		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(error);
	}

}
