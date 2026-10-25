package com.example.demo.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.CompansationProduct;

public interface CompansationProductDao 
	extends JpaRepository<CompansationProduct,String>{

}
