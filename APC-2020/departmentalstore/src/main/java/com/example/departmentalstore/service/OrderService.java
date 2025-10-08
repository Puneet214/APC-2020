package com.example.departmentalstore.service;

import com.example.departmentalstore.model.Inventory;
import com.example.departmentalstore.model.Order;
import com.example.departmentalstore.model.OrderItem;
import com.example.departmentalstore.repository.InventoryRepository;
import com.example.departmentalstore.repository.OrderItemRepository;
import com.example.departmentalstore.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    public Order createOrder(String customerName, String phoneNumber, List<OrderItem> orderItems) {
        double totalAmount = 0;

        // Update inventory and calculate total
        for(OrderItem oi : orderItems) {
            Inventory item = inventoryRepository.findById(oi.getItem().getId()).orElseThrow();
            if(item.getQuantity() < oi.getQuantity()) {
                throw new RuntimeException("Insufficient stock for " + item.getItem_name());
            }
            item.setQuantity(item.getQuantity() - oi.getQuantity());
            inventoryRepository.save(item);

            oi.setPrice(item.getPrice());
            totalAmount += item.getPrice() * oi.getQuantity();
        }

        // Create order
        Order order = new Order();
        order.setCustomer_name(customerName);
        order.setPhone_number(phoneNumber);
        order.setTotal_amount(totalAmount);

        order = orderRepository.save(order);

        // Save order items
        for(OrderItem oi : orderItems) {
            oi.setOrder(order);
            orderItemRepository.save(oi);
        }

        return order;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
}
