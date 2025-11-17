package com.microservices.inventory_service.service;

import com.microservices.inventory_service.dto.InventoryResponse;
import com.microservices.inventory_service.model.Inventory;
import com.microservices.inventory_service.repository.InventoryRepository;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class InventoryService {

    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);
    private final InventoryRepository repository;

    public InventoryService(InventoryRepository repository) {
        this.repository = repository;
    }


  //  @SneakyThrows // generally used to handle exception, don't use this in production
    public List<InventoryResponse> isInStock(List<String> skuCode){
         List<Inventory> inventoryList = repository.findBySkuCodeIn(skuCode);

        /* log.info("execution started");
        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        log.info("execution ended");*/

             return    inventoryList.stream()
                     .map(inventory -> mapToInventoryResp(inventory))
                     .toList();
      }

    private InventoryResponse mapToInventoryResp(Inventory inventory) {

        InventoryResponse inventoryResponse = new InventoryResponse(
                                                inventory.getSkuCode(),
                                        inventory.getQuantity()>0);

        return inventoryResponse;
    }
}
