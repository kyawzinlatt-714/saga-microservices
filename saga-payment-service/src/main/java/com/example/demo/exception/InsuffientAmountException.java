package com.example.demo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class InsuffientAmountException extends ResponseStatusException{
	public InsuffientAmountException() {
		super(HttpStatus.BAD_REQUEST, "Insufficient Amount!");
	}
}
