package com.microservices.order_service.service;

import com.microservices.order_service.dto.InventoryResponse;
import com.microservices.order_service.dto.OrderLineItemsDto;
import com.microservices.order_service.dto.OrderRequest;
import com.microservices.order_service.event.OrderPlacedEvent;
import com.microservices.order_service.model.Order;
import com.microservices.order_service.model.OrderLineItems;
import com.microservices.order_service.repository.OrderRepo;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
@Slf4j
public class OrderServiceImpl implements OrderService{

    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);
    private final OrderRepo orderRepo;
    private final KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;
    private final WebClient.Builder webClient;

    public OrderServiceImpl(OrderRepo orderRepo, KafkaTemplate kafkaTemplate, WebClient.Builder webClient) {
        this.orderRepo = orderRepo;
        this.kafkaTemplate = kafkaTemplate;
        this.webClient = webClient;
    }

    @Override
    public String createOrder(OrderRequest orderRequest) {

        Order order = new Order();

        order.setOrderNumber(UUID.randomUUID().toString());

    List<OrderLineItems> orderLineItemsList=   orderRequest.orderLineItemsDtoList().stream().
                map((this::mapToOrderLineItems)).
                collect(Collectors.toList());

    order.setOrderLineItemsList(orderLineItemsList);

    List<String> skuCodeList = order.getOrderLineItemsList().stream()
            .map(OrderLineItems::getSkuCode).collect(Collectors.toList());
                    //http://localhost:8084/api/inventory //instead of hardcoding host and port, we can replace it with service name (has we have registered services as clients in eureka server)
   InventoryResponse[] inventoryResponses = webClient.build().get().uri("http://inventory-service/api/inventory",
                    uriBuilder -> uriBuilder.queryParam("skuCode", skuCodeList).build())//to trigger request
                    .retrieve().bodyToMono(InventoryResponse[].class) //to retrieve response
                    .block(); //to make it synchronous

       boolean allProductsInStock = Arrays.stream(inventoryResponses).allMatch(InventoryResponse::isInStock);

       if (allProductsInStock){
           orderRepo.save(order);

           Message<OrderPlacedEvent> message = MessageBuilder
                   .withPayload(new OrderPlacedEvent(order.getOrderNumber()))
                   .setHeader(KafkaHeaders.TOPIC, "notificationTopic")
                   .setHeader("spring_json_header_types",
                           "{\"event\":\"com.microservices.notification_service.event.OrderPlacedEvent\"}")
                   .build();

           kafkaTemplate.send(message);

        log.info(String.valueOf(message));
           log.info("order order....");
           //   kafkaTemplate.send("notificationTopic", new OrderPlacedEvent(order.getOrderNumber()));
           return "Order created successfully!";
       }else{
           throw new RuntimeException("Sorry items are not in stock, please try later");
       }
    }

    @Override
    public List<OrderRequest> fetchAllOrders() {

       List<Order> orders = orderRepo.findAll();
       System.out.println("orders: "+orders);

       List<OrderRequest> orderRequests = orders.stream().map((order) -> covertToOrderRequest(order)).collect(Collectors.toList());

        return orderRequests;
    }

    private OrderRequest covertToOrderRequest(Order order) {

        System.out.println("order: "+order);
        List<OrderLineItemsDto> orderLineItemsDtoList = new ArrayList<>();

        List<OrderLineItems> orderLineItemsList = order.getOrderLineItemsList();


        for (OrderLineItems items : orderLineItemsList){
            OrderLineItemsDto orderLineItemsDto = new OrderLineItemsDto(
                        items.getId(), items.getSkuCode(), items.getPrice(), items.getQuantity()
            );
            orderLineItemsDtoList.add(orderLineItemsDto);
        }

        OrderRequest orderRequest = new OrderRequest(orderLineItemsDtoList);

    return orderRequest;
    }

    private OrderLineItems mapToOrderLineItems(OrderLineItemsDto orderLineItemsDto) {

        OrderLineItems orderLineItems = new OrderLineItems();
                orderLineItems.setPrice(orderLineItemsDto.price());
                orderLineItems.setQuantity(orderLineItemsDto.quantity());
                orderLineItems.setSkuCode(orderLineItemsDto.skuCode());
        return orderLineItems;
    }
}
