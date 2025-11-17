package com.microservices.order_service.event;

public record OrderPlacedEvent(String orderNumber) {
}
