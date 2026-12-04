package com.smartpark.smartpark_project.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.smartpark.smartpark_project.dto.LoginRequest;
import com.smartpark.smartpark_project.dto.LoginResponse;
import com.smartpark.smartpark_project.dto.RegisterRequest;
import com.smartpark.smartpark_project.dto.UserResponse;
import com.smartpark.smartpark_project.service.AuthService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@AllArgsConstructor
public class AuthController {
	
	private final AuthService authServise;
	
	//register end point
	@PostMapping("/register")
	public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest registerRequest){
		
		UserResponse response=authServise.register(registerRequest);
		
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}
	
	
	//login end point
	@PostMapping("/login")
	public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request){
		
		LoginResponse response=authServise.login(request);
		
		return ResponseEntity.ok(response);
		
		
	}

}
