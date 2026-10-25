package com.example.demo.rabbitlistener;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderInfo {
	@Id
	private String orderCode;
	private String message;
	private OrderStatus orderStatus;
	
	
	
	public enum OrderStatus{
		ORDER_SUCCESS,
		ORDER_FAIL_FROM_INVENTORY,
		ORDER_FAIL_FROM_PAYMENT
	}
}
