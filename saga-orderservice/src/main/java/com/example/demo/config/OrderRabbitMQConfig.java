package com.example.demo.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.rabbitmq.client.AMQP.Exchange;

@Configuration
public class OrderRabbitMQConfig {
	public static final String AFFABLEBEAN_EXCHANGE = "affable_bean_saga_exchange";
	public static final String INVENTORY_TRANSACTION_QUEUE= "inventory_transaction_queue";
	public static final String ORDER_SUCCESS_QUEUE = "order_success_queue";
	public static final String ORDER_FAILED_FROM_INVENTORY="order_failed_from_inventory";
	public static final String ORDER_FAILED_FROM_PAYMENT="order_failed_from_payment";
	@Bean
	public Queue orderSuccessQueue() {
		return new Queue(ORDER_SUCCESS_QUEUE);
	}
	
	@Bean
	public Queue orderFailedFromInventoryQueue() {
		return new Queue(ORDER_FAILED_FROM_INVENTORY);
	}
	@Bean
	public Queue orderFailedFromPaymentQueue() {
		return new Queue(ORDER_FAILED_FROM_PAYMENT);
	}
	@Bean
	public Binding orderFailedFromPaymentBind(
			TopicExchange exchange,
			Queue orderFailedFromPaymentQueue) {
		return BindingBuilder.bind(orderFailedFromPaymentQueue)
				.to(exchange)
				.with("orderFailedFromPayment.#");
	}
	@Bean
	public Binding orderFailedFromInventoryBind(
			TopicExchange exchange,
			Queue orderFailedFromInventoryQueue) {
		return BindingBuilder.bind(orderFailedFromInventoryQueue)
				.to(exchange)
				.with("orderFailedFromInventory.#");
	}
	@Bean
	public Binding orderSuccessBind(TopicExchange exhExchange,
			Queue orderSuccessQueue) {
		return BindingBuilder.bind(orderSuccessQueue)
				.to(exhExchange)
				.with("order_success.#");
	}
	
	@Bean
	public TopicExchange exchange() {
		return new TopicExchange(AFFABLEBEAN_EXCHANGE);
	}
	@Bean
	public Queue inventoryTransactionQueue() {
		return new Queue(INVENTORY_TRANSACTION_QUEUE);
	}
	@Bean
	public Binding inventoryTransactionBind(Queue inventoryTransactionQueue,
			TopicExchange exchange) {
		return BindingBuilder.bind(inventoryTransactionQueue)
				.to(exchange)
				.with("inventory_transaction.#");
				
	}
	
	@Bean
	public MessageConverter messgaeConverter() {
		return new Jackson2JsonMessageConverter();
	}
}
