package com.example.demo.cart;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import static com.example.demo.config.RabbitMQConfig.*;

import java.security.SecureRandom;

import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;

import com.example.demo.ds.OrderCreateDto;
import com.example.demo.ds.Product;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CartService {
	private final CartRepository cartRepository;
	private final RabbitTemplate rabbitTemplate;
	
	/*
	 * 
	 * username,
	 * accountNumber,
	 * List<CartItem>
	 */
	
	public void checkout(String username,String accountNumber,String email,
			String address,String orderCode) {
		
		var orderDto=new OrderCreateDto(
				orderCode,
				username,
				accountNumber,
				email,
				address,
				getMyCart().getItems()
				);
		rabbitTemplate
			.convertAndSend(AFFABLEBEAN_EXCHANGE,"order_create.#", orderDto);;
		IO.println("Successfully Send OrderService:");
	}
	
	

	public Cart getMyCart() {
		String sessionId=getBrowserSessionId();
		return cartRepository.findById(sessionId)
				.orElseGet(() ->{
					Cart newCart=new Cart();
					newCart.setId(sessionId);
					return newCart;
				});
	}
	public void clearCart() {
		String sessionId=getBrowserSessionId();
		cartRepository.deleteById(sessionId);
	}
	
	public void removeFromCart(int productId) {
		Cart cart=getMyCart();
		cart.removeItem(productId);
		cartRepository.save(cart);
	}
	
	public void increaseQuantity(int productId) {
		Cart cart=getMyCart();
		cart.increaseQuantity(productId);
		cartRepository.save(cart);
	}
	public void decreaseQuantity(int productId) {
		Cart cart=getMyCart();
		cart.decreaseQuantity(productId);
		cartRepository.save(cart);
	}
	
	public void addToCart(Product product) {
		String sessionId=getBrowserSessionId();
		Cart cart=cartRepository.findById(sessionId)
				.orElseGet(()->{
					Cart newCart=new Cart();
					newCart.setId(sessionId);
					return newCart;
				});
		cart.addItem(toCartItem(product));
		cartRepository.save(cart);
	}
	
	
	private CartItem toCartItem(Product product) {
		return new CartItem(
				product.id(),
				product.name(),
				1,
				product.price());
	}
	
	private String getBrowserSessionId() {
		return RequestContextHolder
				.currentRequestAttributes()
				.getSessionId();
	}
	
	
}
