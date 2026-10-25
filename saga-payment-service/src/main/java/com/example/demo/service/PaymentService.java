package com.example.demo.service;

import java.math.BigDecimal;

import java.security.SecureRandom;

import org.aspectj.internal.lang.reflect.DeclareParentsImpl;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.example.demo.dao.AccountDao;
import com.example.demo.dao.TransactionDao;
import com.example.demo.entity.Account;
import com.example.demo.entity.Transaction;
import com.example.demo.entity.TransactionType;
import com.example.demo.exception.AccountAlreadyExistsException;
import com.example.demo.exception.AccountNotFoundException;
import com.example.demo.exception.InsuffientAmountException;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import static com.example.demo.config.RabbitMQPaymentConfig.*;

@Service
@RequiredArgsConstructor
public class PaymentService {
	private final AccountDao accountDao;
	private final TransactionDao transactionDao;
	
	
	public String withdraw(
			String username,
			String accountNumber,
			double amount,
			TransactionType transactionType) {
		Account account = getAccount(username, accountNumber);
		BigDecimal balance=account.getAmount();
		if(amount > balance.doubleValue()) {
			throw new InsuffientAmountException();
			
		}
		BigDecimal updatedAmount=balance.subtract(BigDecimal.valueOf(amount));
		account.setAmount(updatedAmount);
		Transaction transaction=new Transaction();
		transaction.setTransactionType(transactionType);
		account.addTransaction(transactionDao.save(transaction));
		accountDao.save(account);
		return "%s withdraw %s amount successfully!"
				.formatted(username,amount);
	}
	
	@Transactional
	public String transfer(
			String fromUsername,
			String fromAccountNumber,
			String toUserName,
			String toAccountNumber,
			double amount,
			TransactionType transactionType) {
		withdraw(fromUsername, fromAccountNumber, amount, transactionType);
		deposit(toUserName, toAccountNumber, amount, transactionType);
		return "%s transfer amount %s to %s."
				.formatted(fromUsername,amount,toUserName);
	}
	
	public String deposit(
			String username,
			String accountNumber,
			double amount,TransactionType transactionType) {
		Account account = getAccount(username, accountNumber);
		BigDecimal balance=account.getAmount();
		BigDecimal updatedAmount= balance.add(BigDecimal.valueOf(amount));
		account.setAmount(updatedAmount);
		Transaction transaction=new Transaction();
		transaction.setTransactionType(transactionType);
		account.addTransaction(transactionDao.save(transaction));
		accountDao.save(account);
		return "%s successfully add amount %s."
				.formatted(username,amount);
	}

	private Account getAccount(String username, String accountNumber) {
		Account account=accountDao.findByUsernameAndAccountNumber(username, accountNumber)
		.orElseThrow(AccountNotFoundException::new);
		return account;
	}

	private String generateAccountNumber(String username) {
		int generateNum= new SecureRandom().nextInt(100000) + 100000;
		return new StringBuilder()
				.append(username.toUpperCase())
				.append(generateNum)
				.toString();
	}

	// create account
	public String createAccount(String username,double amount) {
		if(accountDao.existsByUsername(username)) {
			throw new AccountAlreadyExistsException();
		}
		Account account=new Account(generateAccountNumber(username),
				username,BigDecimal.valueOf(amount));
		Transaction transaction=new Transaction();
		transaction.setTransactionType(TransactionType.CREATE_ACCOUNT);
		account.addTransaction(transactionDao.save(transaction));
		accountDao.save(account);
		
		return "%s successfully create account with account number :%s."
				.formatted(username,generateAccountNumber(username));
	}
}







