package com.example.demo.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Category;

public interface CateogryDao extends JpaRepository<Category,Long>{

}
