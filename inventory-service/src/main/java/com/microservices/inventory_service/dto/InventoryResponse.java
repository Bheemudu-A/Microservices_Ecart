package com.microservices.inventory_service.dto;


public record InventoryResponse(
         String skuCode,
         boolean isInStock) {

}
