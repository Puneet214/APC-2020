package com.example.departmentalstore.service;

import com.example.departmentalstore.model.Inventory;
import com.example.departmentalstore.repository.InventoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class InventoryService {

    @Autowired
    private InventoryRepository inventoryRepository;

    public void addItem(Inventory item) {
        inventoryRepository.save(item);
    }

    public List<Inventory> getAllItems() {
        return inventoryRepository.findAll();
    }
}
