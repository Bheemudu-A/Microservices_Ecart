package com.microservices.inventory_service.controller;

import com.microservices.inventory_service.dto.InventoryResponse;
import com.microservices.inventory_service.service.InventoryService;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService service;

    public InventoryController(InventoryService service) {
        this.service = service;
    }


    @GetMapping
    public ResponseEntity<List<InventoryResponse>> isInStock(@RequestParam("skuCode") List<String> skuCode){
       return new ResponseEntity<>(service.isInStock(skuCode), HttpStatus.OK);
    }
}
