package com.microservices.orderservice.dto;

public record ProductRequest(
        long id,
         String name,
         String description,
         double price) {
}
