package com.example.demo.cart;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

import lombok.Data;

@RedisHash("Cart")
@Data
public class Cart {
	@Id
	private String id;
	private Set<CartItem> items=new LinkedHashSet<>();
	
	public void addItem(CartItem item) {
		items.add(item);
	}
	
	public void removeItem(int productId) {
		items.removeIf(item -> item.getId() == productId);
	}
	public void decreaseQuantity(int productId) {
		items = items.stream()
				.map(c ->{
					if(c.getId() == productId && c.getQuantity() > 1) {
						c.setQuantity(c.getQuantity() - 1);
					}
					return c;
				})
				.collect(Collectors.toSet());
	}
	public void increaseQuantity(int productId) {
		 items = items.stream()
				 .map( c ->{
					 if(c.getId() == productId) {
						 c.setQuantity(c.getQuantity() + 1);
					 }
					 return c;
				 })
				 .collect(Collectors.toSet());
				 
	}
	
	
}
