package com.microservices.order_service.dto;


public record InventoryResponse(
         String skuCode,
         boolean isInStock) {

}
