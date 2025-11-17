package com.microservices.orderservice.service;


import com.microservices.orderservice.dto.ProductMapper;
import com.microservices.orderservice.dto.ProductRequest;
import com.microservices.orderservice.dto.ProductResponse;
import com.microservices.orderservice.model.Product;
import com.microservices.orderservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
//@RequiredArgsConstructor
public class ProductServiceImpl implements  ProductService{

    private final ProductRepository repository;

    //instead of creating constuctors we can use @RequiredArgsConstructor if lombok added in dependencies
    public ProductServiceImpl(ProductRepository repository) {
        this.repository = repository;
    }


    @Override
    public ProductResponse createProduct(ProductRequest request) {

        Product product = new Product(
                request.name(),
                request.description(), request.price());

      Product response =  repository.save(product);
        return ProductMapper.mapToResponseDto(response);
    }

    @Override
    public List<ProductResponse> getAllProducts() {

        List<Product> products = repository.findAll();

       return products.stream().
                map(product -> ProductMapper.mapToResponseDto(product))
                .collect(Collectors.toList());
    }
}
