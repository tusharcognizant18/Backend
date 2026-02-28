package com.cts.riskguard.product.product.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cts.riskguard.product.product.domain.Product;
import com.cts.riskguard.product.product.domain.ProductType;

public interface ProductRepository extends JpaRepository<Product, Long> {
	List<Product> findByProductType(ProductType type);
}

