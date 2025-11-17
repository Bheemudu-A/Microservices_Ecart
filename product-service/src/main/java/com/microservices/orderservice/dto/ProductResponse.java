package com.microservices.orderservice.dto;

public record ProductResponse(long id,
                              String name,
                              String description,
                              double price) {
}
