package com.example.demo.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.PaymentTransactionLog;

public interface PaymentTransactionLogDao extends JpaRepository<PaymentTransactionLog,String>{

}
