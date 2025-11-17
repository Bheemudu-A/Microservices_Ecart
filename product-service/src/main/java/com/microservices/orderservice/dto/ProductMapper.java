package com.microservices.orderservice.dto;

import com.microservices.orderservice.model.Product;

public class ProductMapper {

    public static ProductResponse mapToResponseDto(Product product){

        ProductResponse response = new ProductResponse(product.getId(),
                                                        product.getName(),
                                                        product.getDescription(),
                                                        product.getPrice());

        return response;
    }
}
