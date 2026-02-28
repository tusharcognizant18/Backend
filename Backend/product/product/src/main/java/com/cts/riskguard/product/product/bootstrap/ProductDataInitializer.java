package com.cts.riskguard.product.product.bootstrap;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.cts.riskguard.product.product.domain.CoverageLevel;
import com.cts.riskguard.product.product.domain.Product;
import com.cts.riskguard.product.product.domain.ProductType;
import com.cts.riskguard.product.product.repo.ProductRepository;

@Configuration
public class ProductDataInitializer {

	@Bean
	CommandLineRunner seedProducts(ProductRepository productRepository) {
		return args -> {
			if (productRepository.count() > 0) {
				return;
			}

			List<Product> products = List.of(
					// Health
					Product.builder().name("Basic Health Insurance").description("Basic Health Insurance")
							.productType(ProductType.HEALTH).coverageLevel(CoverageLevel.BASIC)
							.basePrice(300000d).minCoverage(100000d).maxCoverage(300000d).build(),
					Product.builder().name("Standard Health Insurance").description("Standard Health Insurance")
							.productType(ProductType.HEALTH).coverageLevel(CoverageLevel.STANDARD)
							.basePrice(500000d).minCoverage(200000d).maxCoverage(500000d).build(),
					Product.builder().name("Premium Health Insurance").description("Premium Health Insurance")
							.productType(ProductType.HEALTH).coverageLevel(CoverageLevel.PREMIUM)
							.basePrice(800000d).minCoverage(300000d).maxCoverage(1000000d).build(),

					// Motor
					Product.builder().name("Basic Motor Insurance").description("Basic Motor Insurance")
							.productType(ProductType.MOTOR).coverageLevel(CoverageLevel.BASIC)
							.basePrice(400000d).minCoverage(30000d).maxCoverage(200000d).build(),
					Product.builder().name("Standard Motor Insurance").description("Standard Motor Insurance")
							.productType(ProductType.MOTOR).coverageLevel(CoverageLevel.STANDARD)
							.basePrice(700000d).minCoverage(100000d).maxCoverage(400000d).build(),
					Product.builder().name("Premium Motor Insurance").description("Premium Motor Insurance")
							.productType(ProductType.MOTOR).coverageLevel(CoverageLevel.PREMIUM)
							.basePrice(1000000d).minCoverage(200000d).maxCoverage(800000d).build(),

					// Life
					Product.builder().name("Basic Life Insurance").description("Basic Life Insurance")
							.productType(ProductType.LIFE).coverageLevel(CoverageLevel.BASIC)
							.basePrice(250000d).minCoverage(500000d).maxCoverage(1000000d).build(),
					Product.builder().name("Standard Life Insurance").description("Standard Life Insurance")
							.productType(ProductType.LIFE).coverageLevel(CoverageLevel.STANDARD)
							.basePrice(500000d).minCoverage(1000000d).maxCoverage(2000000d).build(),
					Product.builder().name("Premium Life Insurance").description("Premium Life Insurance")
							.productType(ProductType.LIFE).coverageLevel(CoverageLevel.PREMIUM)
							.basePrice(800000d).minCoverage(2000000d).maxCoverage(5000000d).build());

			productRepository.saveAll(products);
		};
	}
}

