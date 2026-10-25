package com.example.demo.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class PaymentTransactionLog {
	@Id
	private String orderCode;
	private LocalDateTime occuredAt=
			LocalDateTime.now();
	
	@Enumerated(EnumType.STRING)
	private PaymentStatus paymentStatus;
	
	
	public PaymentTransactionLog(
			String orderCode, 
			PaymentStatus paymentStatus) {
		super();
		this.orderCode = orderCode;
		this.paymentStatus = paymentStatus;
	}


	public enum PaymentStatus{
		FAILED,
		SUCCESS
	}

}
