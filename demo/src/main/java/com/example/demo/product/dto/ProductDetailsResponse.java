package com.example.demo.product.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDetailsResponse {

    private ProductResponse product;
    private ExternalVendorInfo externalInfo;
}
