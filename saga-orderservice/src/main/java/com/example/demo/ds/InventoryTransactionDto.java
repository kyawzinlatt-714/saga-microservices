package com.example.demo.ds;

import java.util.List;

import com.example.demo.entity.CartItem;

public record InventoryTransactionDto(
		String orderCode,
		String username,
		String accountNumber,
		List<CartItem> cartItems) {

}