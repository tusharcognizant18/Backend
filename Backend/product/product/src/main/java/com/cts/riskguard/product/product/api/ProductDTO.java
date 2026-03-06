package com.cts.riskguard.product.product.api;

import com.cts.riskguard.product.product.domain.CoverageLevel;
import com.cts.riskguard.product.product.domain.ProductType;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDTO {

    @NotBlank
    private String name;

    @Size(max = 1000)
    private String description;

    @NotNull
    @JsonProperty("productType")
    private ProductType productType;

    @NotNull
    @JsonProperty("coverageLevel")
    private CoverageLevel coverageLevel;

    @NotNull
    private Double basePrice;

    private Double minCoverage;
    private Double maxCoverage;
}
