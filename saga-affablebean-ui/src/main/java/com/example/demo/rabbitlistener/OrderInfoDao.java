package com.example.demo.rabbitlistener;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderInfoDao extends JpaRepository<OrderInfo,String>{

}
