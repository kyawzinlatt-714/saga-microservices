package com.example.demo.service;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.example.demo.dao.PaymentTransactionLogDao;
import com.example.demo.ds.PaymentTransactionDto;
import com.example.demo.entity.PaymentTransactionLog;
import com.example.demo.entity.PaymentTransactionLog.PaymentStatus;
import com.example.demo.entity.TransactionType;
import com.example.demo.exception.InsuffientAmountException;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import static com.example.demo.config.RabbitMQPaymentConfig.*;

@Service
@RequiredArgsConstructor
public class PaymentRabbitMQService {
	private final PaymentService paymentService;
	private final PaymentTransactionLogDao paymentTransactionLogDao;
	private final RabbitTemplate rabbitTemplate;
	
	//@Transactional
	@RabbitListener(queues = "payment_transaction_queue")
	public void paymentTransaction(PaymentTransactionDto dto) {
		var paymentTransactionLog=paymentTransactionLogDao
				.findById(dto.orderNumber());
		if(paymentTransactionLog.isPresent()) {
			return;
		}
		try {
			paymentService.transfer(
					dto.username(),
					dto.accountNumber(),
					"john",
					"JOHN198737",
					dto.amount(),
					TransactionType.TRANSFER);
			PaymentTransactionLog log=new PaymentTransactionLog(dto.orderNumber(),
					PaymentStatus.SUCCESS);
			paymentTransactionLogDao.save(log);
			
			rabbitTemplate.convertAndSend(AFFABLEBEAN_EXCHANGE
					,"payment_success.#",dto.orderNumber());
		}catch (InsuffientAmountException e) {
			rabbitTemplate.convertAndSend(AFFABLEBEAN_EXCHANGE,
					"paymentFail.#",dto.orderNumber());
		}
		
	
	}
}
