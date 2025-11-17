package com.microservices.orderservice.controller;

import com.microservices.orderservice.dto.ProductRequest;
import com.microservices.orderservice.dto.ProductResponse;
import com.microservices.orderservice.service.ProductService;
import com.microservices.orderservice.service.ProductServiceImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }


    @PostMapping("/create")
    public ResponseEntity<ProductResponse> createProduct(@RequestBody ProductRequest productRequest){

         ProductResponse productResponse = service.createProduct(productRequest);
         return new ResponseEntity<>(productResponse, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> fetchAllProducts(){
       return new ResponseEntity<>(service.getAllProducts(), HttpStatus.OK);
    }

}
