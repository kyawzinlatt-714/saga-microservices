package com.example.demo.dao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Inventory;

public interface ProductInventoryDao extends JpaRepository<Inventory,Long>{
	Optional<Inventory> findByProductId(int productId);
}
