package com.example.demo.ds;

public record PaymentTransactionDto(
		String username,
		String accountNumber,
		double amount,
		String orderNumber) {

}
