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
public class RabbitMQConfig {
	public static final String AFFABLEBEAN_EXCHANGE = "affable_bean_saga_exchange";
	public static final String ORDER_CREATE_QUEUE = "order_create_queue";
	@Bean
	public TopicExchange exchange() {
		return new TopicExchange(AFFABLEBEAN_EXCHANGE);
	}
	@Bean
	public Queue orderCreateQueue() {
		return new Queue(ORDER_CREATE_QUEUE);
	}
	@Bean
	public Binding bindOrder(Queue orderCreateQueue,TopicExchange exchange) {
		return BindingBuilder.bind(orderCreateQueue)
				.to(exchange).with("order_create.#");
	}
	
	@Bean
	public MessageConverter messgaeConverter() {
		return new Jackson2JsonMessageConverter();
	}
}
