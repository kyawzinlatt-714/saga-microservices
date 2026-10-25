package com.example.demo.service;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.example.demo.dao.OrderDao;
import com.example.demo.ds.InventoryTransactionDto;
import com.example.demo.ds.OrderCreateDto;
import com.example.demo.entity.CartItem;
import com.example.demo.entity.Order;
import com.example.demo.entity.Order.OrderStatus;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import static com.example.demo.config.OrderRabbitMQConfig.*;

@Service
@RequiredArgsConstructor
public class OrderService {
	private final RabbitTemplate rabbitTemplate;
	private final OrderDao orderDao;
	
	@RabbitListener(queues = "payment_success_queue")
	public void changeOrderStatusToSuccess(String orderNumber) {
		orderDao.findByOrderCode(orderNumber)
			.ifPresent(order ->{
				order.setOrderStatus(OrderStatus.SUCCESS);
				orderDao.save(order);
			});
		rabbitTemplate.convertAndSend(AFFABLEBEAN_EXCHANGE,"order_success.#",
				orderNumber);
	}
	@RabbitListener(queues = "inventory_fail_from_payment_queue")
	public void failedOrderFromPayment(String orderId) {
		orderDao.findByOrderCode(orderId)
			.ifPresent(order ->{
				if(order.getOrderStatus() == OrderStatus.FAIL_FROM_PAYMENT) {
					return;
				}
				order.setOrderStatus(OrderStatus.FAIL_FROM_PAYMENT);
				orderDao.save(order);
				
				rabbitTemplate.convertAndSend(AFFABLEBEAN_EXCHANGE,
						"orderFailedFromPayment.#",orderId);
			});
	}
	@Transactional
	@RabbitListener(queues = "inventory_fail_queue")
	public void failedInventory(String orderId) {
	    orderDao.findByOrderCode(orderId).ifPresent(order -> {
	        
	        if (order.getOrderStatus() == OrderStatus.FAIL_FROM_INVENTORY) {
	            return;
	        }
	        
	        order.setOrderStatus(OrderStatus.FAIL_FROM_INVENTORY);
	        orderDao.save(order);

	        // State ပြောင်းလဲမှု အောင်မြင်မှသာ နောက် Message ပို့မည်
	        rabbitTemplate.convertAndSend(
	            AFFABLEBEAN_EXCHANGE,
	            "orderFailedFromInventory.#",
	            orderId
	        );
	    });
	}
	
	
	@RabbitListener(queues = "order_create_queue")
	public void crateOrder(OrderCreateDto orderCreateDto) {
		List<CartItem> cartItems=new ArrayList<>();
		cartItems.addAll(orderCreateDto.cartITems());
		orderDao.findByOrderCode(orderCreateDto.orderCode())
			.ifPresentOrElse(e ->{
				System.out.println("Alerady Existed.");
			}, ()->{
				
				Order order=new Order(
						orderCreateDto.orderCode(),
						orderCreateDto.username(), 
						orderCreateDto.accountNumber(),
						orderCreateDto.email(),
						orderCreateDto.address(),
						cartItems);
				order.setOrderStatus(OrderStatus.PENDING);
				orderDao.save(order);
			});
		
		var inventory=new InventoryTransactionDto(
				orderCreateDto.orderCode(), 
				orderCreateDto.username(),
				orderCreateDto.accountNumber(),
				cartItems);
		
		rabbitTemplate.convertAndSend(AFFABLEBEAN_EXCHANGE,
				"inventory_transaction.#",inventory);
		
	}
}
