package com.naik.Ecomm.service;

import com.naik.Ecomm.dto.OrderDTO;
import com.naik.Ecomm.dto.OrderItemDTO;
import com.naik.Ecomm.model.OrderItem;
import com.naik.Ecomm.model.Orders;
import com.naik.Ecomm.model.Product;
import com.naik.Ecomm.model.User;
import com.naik.Ecomm.repo.OrderRepository;
import com.naik.Ecomm.repo.ProductRepository;
import com.naik.Ecomm.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderService {
    public List<OrderDTO> getAllOrders;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private ProductRepository productRepository;
    public OrderDTO placeOrder(Long userId, Map<Long, Integer> productQuantities, double totalAmount) {
       User user= userRepository.findById(userId)
                .orElseThrow(()->new RuntimeException("user not found"));
       Orders order = new Orders();
       order.setUser(user);
       order.setOrderDate(new Date());
       order.setStatus("pending");
       order.setTotalAmount(totalAmount);
        List<OrderItem>orderItems=new ArrayList<>();
        List<OrderItemDTO>orderItemDTOS=new ArrayList<>();
        for(Map.Entry<Long, Integer> entry:productQuantities.entrySet())
        {
         Product product= productRepository.findById(entry.getKey())
                 .orElseThrow(()->new RuntimeException("product not found"));
         OrderItem orderItem=new OrderItem();
         orderItem.setOrder(order);
         orderItem.setProduct(product);
         orderItem.setQuantity(entry.getValue());
         orderItems.add(orderItem);

         orderItemDTOS.add(new OrderItemDTO(product.getName(),product.getPrice(),entry.getValue()));


        }
           order.setOrderItems(orderItems);
        Orders savedOrder=orderRepository.save(order);
        return new OrderDTO(savedOrder.getId(),savedOrder.getTotalAmount(),savedOrder.getStatus(),savedOrder.getOrderDate(),orderItemDTOS);

    }
    public List<OrderDTO> getAllOrders(){
        List<Orders>orders=orderRepository.findAllOrdersWithUsers();
        return orders.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    private OrderDTO convertToDTO(Orders orders) {
       List<OrderItemDTO> OrderItems= orders.getOrderItems().stream()
               .map(item -> new OrderItemDTO(item.getProduct().getName(),item.getProduct().getPrice(),item.getQuantity())).collect(Collectors.toList());
        return new OrderDTO((long) orders.getId(),orders.getTotalAmount(),orders.getStatus(),orders.getOrderDate(),
                orders.getUser()!=null ? orders.getUser().getName():"unknown",
                orders.getUser()!=null? orders.getUser().getEmail():"unknown",OrderItems);

    }

    public List<OrderDTO> getOrderByuser(Long userId)
    {
        Optional<User> userOp =userRepository.findById(userId);
        if(userOp.isEmpty())
        {
            throw new RuntimeException("user not found");
        }
        User user=userOp.get();
      List<Orders> ordersList =  orderRepository.findByUser(user);
      return ordersList.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
}
