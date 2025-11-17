package com.microservices.orderservice.service;

import com.microservices.orderservice.dto.ProductRequest;
import com.microservices.orderservice.dto.ProductResponse;

import java.util.List;

public interface ProductService {

    ProductResponse createProduct(ProductRequest request);

    List<ProductResponse> getAllProducts();

}
