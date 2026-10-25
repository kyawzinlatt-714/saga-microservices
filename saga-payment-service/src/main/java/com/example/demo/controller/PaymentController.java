package com.example.demo.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entity.TransactionType;
import com.example.demo.service.PaymentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {
	private final PaymentService paymentSevie;
	
	public record TransferDto(
			String fromAccountNumber,
			String toUsername,
			String toAccountNumber,
			double amount) {
		
	}
	@PostMapping("/transfer")
	public ResponseEntity<String> transfer(
			@RequestBody TransferDto transferDto,
			@AuthenticationPrincipal Jwt jwt){
		String returnString= paymentSevie
				.transfer(jwt.getSubject()
						, transferDto.fromAccountNumber
						, transferDto.toUsername
						, transferDto.toAccountNumber
						, transferDto.amount
						, TransactionType.TRANSFER);
		return ResponseEntity.ok().body(returnString);
	}
	
	// http://localhost:8080/api/payment/withdraw?amount=500&account=MARY159380
	@PostMapping("/withdraw")
	public ResponseEntity<String> withdraw(
			@AuthenticationPrincipal Jwt jwt,
			@RequestParam(name="amount")double amount,
			@RequestParam(name="account")String accountNumber){
		String returnString= paymentSevie.withdraw(jwt.getSubject(),
				accountNumber, amount,TransactionType.WITHDRAW);
		return ResponseEntity.ok().body(returnString);
	}
	
	//http://localhost:8080/api/payment/deposit?amount=1000&accountNumber=MARY159380
	@PostMapping("/deposit")
	public ResponseEntity<String> deposit(
			@AuthenticationPrincipal Jwt jwt,
			@RequestParam(name="accountNumber")String accountNumber,
			@RequestParam(name="amount")double amount){
		String returnString=paymentSevie
				.deposit(jwt.getSubject(), accountNumber, amount
						,TransactionType.DEPOSIT);
		return ResponseEntity.ok().body(returnString);
	}
	@PostMapping("/create-account")
	public ResponseEntity<String> createAccount(
			@AuthenticationPrincipal Jwt jwt,
			@RequestParam(defaultValue = "0.0",required = false)double amount){
		String returnString = paymentSevie.createAccount(jwt.getSubject(),
				amount);
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(returnString);
	}
	
	@GetMapping("/hello")
	public String testPayment() {
		return "Hello From Payment!";
	}

}
