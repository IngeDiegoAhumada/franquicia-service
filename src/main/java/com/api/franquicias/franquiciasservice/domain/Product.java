package com.api.franquicias.franquiciasservice.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    private String id;
    private String franchiseId;
    private String branchId;
    private String name;
    private String description;
    private Integer stock;
    private BigDecimal price;
    private String status;
}