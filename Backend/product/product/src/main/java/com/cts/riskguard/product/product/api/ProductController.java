package com.cts.riskguard.product.product.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.cts.riskguard.product.product.domain.CoverageLevel;
import com.cts.riskguard.product.product.domain.Product;
import com.cts.riskguard.product.product.domain.ProductType;
import com.cts.riskguard.product.product.service.ProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Validated
public class ProductController {

	private final ProductService productService;

	@GetMapping
	public List<Product> getAll() {
		return productService.getAllProducts();
	}

	@GetMapping("/{id}")
	public Product getById(@PathVariable Long id) {
		return productService.getProductById(id);
	}

	/**
	 * Search products by type and/or coverage level.
	 * Example: /api/products/search?productType=HEALTH&coverageLevel=BASIC
	 */
	@GetMapping("/search")
	public List<Product> search(
			@RequestParam(required = false) ProductType productType,
			@RequestParam(required = false) CoverageLevel coverageLevel) {
		return productService.searchProducts(productType, coverageLevel);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Product create(@Valid @RequestBody ProductDTO dto) {
		return productService.createProduct(dto);
	}

	@PutMapping("/{id}")
	public Product update(@PathVariable Long id, @Valid @RequestBody ProductDTO dto) {
		return productService.updateProduct(id, dto);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		productService.deleteProduct(id);
	}
}

