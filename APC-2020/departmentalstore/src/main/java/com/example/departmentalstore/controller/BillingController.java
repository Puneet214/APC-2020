package com.example.departmentalstore.controller;

import com.example.departmentalstore.model.Inventory;
import com.example.departmentalstore.model.OrderItem;
import com.example.departmentalstore.service.InventoryService;
import com.example.departmentalstore.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
public class BillingController {

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private OrderService orderService;

    // Temporary bill items (in-memory list)
    private List<OrderItem> currentBill = new ArrayList<>();

    // Load billing page
    @GetMapping("/billing")
    public String billingPage(Model model, @ModelAttribute("errorMessage") String errorMessage) {
        model.addAttribute("items", inventoryService.getAllItems());
        model.addAttribute("currentBill", currentBill);

        if (errorMessage != null && !errorMessage.isEmpty()) {
            model.addAttribute("errorMessage", errorMessage);
        }

        return "billing";
    }

    // Add item to current bill
    @PostMapping("/billing/addItem")
    public String addItemToBill(@RequestParam Long itemId,
                                @RequestParam int quantity,
                                RedirectAttributes redirectAttributes) {

        Inventory item = inventoryService.getAllItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Item not found"));

        // ✅ Check stock before adding
        if (quantity > item.getQuantity()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "⚠️ Only " + item.getQuantity() + " units of " + item.getItem_name() + " are available.");
            return "redirect:/billing";
        }

        OrderItem oi = new OrderItem();
        oi.setItem(item);
        oi.setQuantity(quantity);
        currentBill.add(oi);

        return "redirect:/billing";
    }

    // Create a final order
    @PostMapping("/billing/createOrder")
    public String createOrder(@RequestParam String customerName,
                              @RequestParam String phoneNumber,
                              RedirectAttributes redirectAttributes) {
        if (currentBill.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "⚠️ Cannot create an empty order.");
            return "redirect:/billing";
        }

        orderService.createOrder(customerName, phoneNumber, currentBill);
        currentBill.clear();
        return "redirect:/billing";
    }
}
