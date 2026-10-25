package com.example.demo.exception;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalPaymentException 
	extends ResponseEntityExceptionHandler{
	
	@ExceptionHandler({
		AccountAlreadyExistsException.class,
		InsuffientAmountException.class,
		AccountNotFoundException.class})
	public ResponseEntity globalExceptionHandler(Exception ex,
			WebRequest request)
		throws Exception{
		String message=Objects.isNull(ex) ? "Unknown Error" : ex.getMessage();
		LocalDateTime occuredAt=LocalDateTime.now();
		var error=Map.of(
				"message",message,
				"occuredAt",occuredAt,
				"status",HttpStatus.BAD_REQUEST
				);
		return handleExceptionInternal(
				ex,
				error,
				new HttpHeaders(),
				HttpStatus.BAD_REQUEST
				, request);
	}
}
