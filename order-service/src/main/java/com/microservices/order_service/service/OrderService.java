package com.microservices.order_service.service;

import com.microservices.order_service.dto.OrderRequest;

import java.util.List;

public interface OrderService {

    String createOrder(OrderRequest orderRequest);

    List<OrderRequest> fetchAllOrders();

}
