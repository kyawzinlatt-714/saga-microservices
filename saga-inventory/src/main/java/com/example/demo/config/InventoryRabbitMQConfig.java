package com.example.demo.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InventoryRabbitMQConfig {
	public static final String AFFABLEBEAN_EXCHANGE = "affable_bean_saga_exchange";
	public static final String PAYMENT_TRANSACTION_QUEUE = "payment_transaction_queue";
	public static final String INVENTORY_FAIL_QUEUE ="inventory_fail_queue";
	public static final String INVENTORY_FAIL_FROM_PAYMENT_QUEUE="inventory_fail_from_payment_queue";
	@Bean
	public TopicExchange exchange() {
		return new TopicExchange(AFFABLEBEAN_EXCHANGE);
	}
	@Bean
	public Queue paymentTransactionQueue() {
		return new Queue(PAYMENT_TRANSACTION_QUEUE);
	}
	@Bean
	public Binding inventoryFailedFromPaymentBind(
			TopicExchange exchange,
			Queue inventoryFailedFromPaymentQueue) {
		return BindingBuilder.bind(inventoryFailedFromPaymentQueue)
				.to(exchange)
				.with("inventoryFailedFromPaymentQueue.#");
	}
	@Bean
	public Queue inventoryFailedFromPaymentQueue() {
		return new Queue(INVENTORY_FAIL_FROM_PAYMENT_QUEUE);
	}
	@Bean
	public Queue inventoryFailQueue() {
		return new Queue(INVENTORY_FAIL_QUEUE);
	}
	@Bean
	public Binding inventoryFaifBind(TopicExchange exchange,
			Queue inventoryFailQueue) {
		return BindingBuilder.bind(inventoryFailQueue)
				.to(exchange).with("inventory_fail.#");
	}
	@Bean
	public Binding paymentBind(TopicExchange exchange,
			Queue paymentTransactionQueue) {
		return BindingBuilder.bind(paymentTransactionQueue)
				.to(exchange)
				.with("payment_transaction.#");
	}
	
	@Bean
	public MessageConverter messgaeConverter() {
		return new Jackson2JsonMessageConverter();
	}
}
