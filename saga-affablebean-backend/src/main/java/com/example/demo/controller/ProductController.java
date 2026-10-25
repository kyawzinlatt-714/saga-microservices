package com.example.demo.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.service.annotation.GetExchange;

import com.example.demo.dto.ProductDto;
import com.example.demo.service.ProductService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/backend/products")
@RequiredArgsConstructor
public class ProductController {
	private final ProductService productService;
	@GetMapping("/{categoryName}")
	public List<ProductDto> 
		findAllProducts(@PathVariable String categoryName){
		return productService.listProduct(categoryName);
	}
	@GetMapping("/product/{id}")
	public ProductDto findProductById(@PathVariable int id) {
		return productService.findProductById(id);
	}
}





