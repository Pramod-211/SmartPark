package com.smartpark.smartpark_project.exception;


public class EmailAlreadyExistException extends RuntimeException{
	
	public EmailAlreadyExistException(String message) {
		super(message);
	}
}
