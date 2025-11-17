package com.microservices.order_service.controller;

import com.microservices.order_service.dto.OrderRequest;
import com.microservices.order_service.service.OrderService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }


    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    @CircuitBreaker(name = "inventory", fallbackMethod = "fallBackMethod")
    @TimeLimiter(name = "inventory")
    @Retry(name = "inventory")
    public CompletableFuture<String> createOrder(@RequestBody OrderRequest request){
        return CompletableFuture.supplyAsync(() -> orderService.createOrder(request));
    }

    public CompletableFuture<String> fallBackMethod(OrderRequest request, RuntimeException exception){
        return CompletableFuture.supplyAsync(() ->"Oops! something went wrong, please order after sometime!");
    }

    @GetMapping("/fetch_allorders")
    public ResponseEntity<List<OrderRequest>> fetchAllOrders(){
      List<OrderRequest> orderRequestList = orderService.fetchAllOrders();
        return new ResponseEntity<>(orderRequestList, HttpStatus.OK);
    }
}
