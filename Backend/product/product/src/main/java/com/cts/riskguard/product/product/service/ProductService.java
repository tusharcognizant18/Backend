package com.cts.riskguard.product.product.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.cts.riskguard.product.product.api.ProductDTO;
import com.cts.riskguard.product.product.domain.CoverageLevel;
import com.cts.riskguard.product.product.domain.Product;
import com.cts.riskguard.product.product.domain.ProductType;
import com.cts.riskguard.product.product.repo.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

	private final ProductRepository productRepository;

	@Transactional(readOnly = true)
	public List<Product> getAllProducts() {
		return productRepository.findAll();
	}

	@Transactional(readOnly = true)
	public Product getProductById(Long id) {
		return productRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
	}

	@Transactional(readOnly = true)
	public List<Product> searchProducts(ProductType productType, CoverageLevel coverageLevel) {
		if (productType != null && coverageLevel != null) {
			return productRepository.findByProductTypeAndCoverageLevel(productType, coverageLevel);
		} else if (productType != null) {
			return productRepository.findByProductType(productType);
		} else if (coverageLevel != null) {
			return productRepository.findByCoverageLevel(coverageLevel);
		} else {
			return productRepository.findAll();
		}
	}

	public Product createProduct(ProductDTO dto) {
		Product product = Product.builder()
				.name(dto.getName())
				.description(dto.getDescription())
				.productType(dto.getProductType())
				.coverageLevel(dto.getCoverageLevel())
				.basePrice(dto.getBasePrice())
				.minCoverage(dto.getMinCoverage())
				.maxCoverage(dto.getMaxCoverage())
				.build();

		return productRepository.save(product);
	}

	public Product updateProduct(Long id, ProductDTO dto) {
		Product existing = getProductById(id);

		existing.setName(dto.getName());
		existing.setDescription(dto.getDescription());
		existing.setProductType(dto.getProductType());
		existing.setCoverageLevel(dto.getCoverageLevel());
		existing.setBasePrice(dto.getBasePrice());
		existing.setMinCoverage(dto.getMinCoverage());
		existing.setMaxCoverage(dto.getMaxCoverage());

		return productRepository.save(existing);
	}

	public void deleteProduct(Long id) {
		Product existing = getProductById(id);
		productRepository.delete(existing);
	}
}

