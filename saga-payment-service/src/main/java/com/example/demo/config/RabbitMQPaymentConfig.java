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
public class RabbitMQPaymentConfig {
	public static final String PAYMENT_SUCCESS_QUEUE = "payment_success_queue";
	public static final String AFFABLEBEAN_EXCHANGE = "affable_bean_saga_exchange";
	public static final String PAYMENT_FAIL_QUEUE="payment_fail_queue";
	@Bean
	public TopicExchange exchange() {
		return new TopicExchange(AFFABLEBEAN_EXCHANGE);
	}
	@Bean
	public Queue paymentSuccessQueue() {
		return new Queue(PAYMENT_SUCCESS_QUEUE);
	}
	@Bean
	public Queue paymentFailQueue() {
		return new Queue(PAYMENT_FAIL_QUEUE);
	}
	@Bean
	public Binding paymentFailBinding(TopicExchange exchange,
			Queue paymentFailQueue) {
		return BindingBuilder.bind(paymentFailQueue)
				.to(exchange)
				.with("paymentFail.#");
	}
	@Bean
	public Binding binding(TopicExchange exchange,
			Queue paymentSuccessQueue) {
		return BindingBuilder.bind(paymentSuccessQueue)
				.to(exchange)
				.with("payment_success.#");
	}
	@Bean
	public MessageConverter messgaeConverter() {
		return new Jackson2JsonMessageConverter();
	}
}
