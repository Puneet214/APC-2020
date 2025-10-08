package com.example.departmentalstore.controller;

import com.example.departmentalstore.model.Inventory;
import com.example.departmentalstore.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    @GetMapping("/inventory")
    public String inventoryForm(Model model) {
        model.addAttribute("inventory", new Inventory());
        model.addAttribute("items", inventoryService.getAllItems());
        return "inventory";
    }

    @PostMapping("/inventory/add")
    public String addInventory(@ModelAttribute Inventory inventory) {
        inventoryService.addItem(inventory);
        return "redirect:/inventory";
    }
}
