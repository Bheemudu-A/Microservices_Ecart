package com.microservices.order_service.dto;

public record OrderLineItemsDto(Long id,
         String skuCode,
         Double price,
         Integer quantity) {


}
