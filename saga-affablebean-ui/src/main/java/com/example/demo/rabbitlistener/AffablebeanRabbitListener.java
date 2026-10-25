package com.example.demo.rabbitlistener;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.example.demo.rabbitlistener.OrderInfo.OrderStatus;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AffablebeanRabbitListener {
	private final OrderInfoDao orderInfoDao;
	
	@RabbitListener(queues = "order_failed_from_inventory")
	public void OrderFailedFromInventory(String orderNumber) {
		changeOrderStatus(OrderStatus.ORDER_FAIL_FROM_INVENTORY,
				orderNumber,
				"Order %s is failed form inventory."
				.formatted(orderNumber));
	}
	@RabbitListener(queues = "order_failed_from_payment")
	public void orderFailedFromPayment(String orderNumber) {
		changeOrderStatus(OrderStatus.ORDER_FAIL_FROM_PAYMENT, orderNumber,
				"Order %s is failed from Payment."
				.formatted(orderNumber));
	}
	
	@RabbitListener(queues = "order_success_queue")
	public void orderSuccessListener(String orderNumber) {
		System.out.println("Success Listener::"+ orderNumber);
		changeOrderStatus(OrderStatus.ORDER_SUCCESS, orderNumber,
				"Order %s is successed!".formatted(orderNumber));
	}
	public void changeOrderStatus(OrderStatus orderStatus,
			String orderCode,String message) {
		orderInfoDao.findById(orderCode)
			.ifPresentOrElse(orderInfo ->{
				IO.println("OrderInfo Already Existed.");
				return;
			}, ()->{
				OrderInfo orderInfo=
						new OrderInfo(orderCode, message, orderStatus);
				orderInfoDao.save(orderInfo);
			});
	}
}
