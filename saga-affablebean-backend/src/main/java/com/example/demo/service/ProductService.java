package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.dao.ProductDao;
import com.example.demo.dto.ProductDto;
import com.example.demo.entity.Product;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {
	
	private final ProductDao productDao;
	
	public List<ProductDto> listProduct(String categoryName){
		return productDao.findProductsByCategoryName(categoryName)
				.stream()
				.map(this::toDto)
				.toList();
	}
	
	public ProductDto findProductById(int id) {
		return productDao.findById(id)
				.map(this::toDto)
				.orElseThrow();
	}
	
	private ProductDto toDto(Product product) {
		return new ProductDto(
				product.getId(),
				product.getName(),
				product.getPrice(),
				product.getDescription()
				);
	}

}
