package com.example.orderprocessing.service;

import com.example.orderprocessing.config.RabbitMQConfig;
import com.example.orderprocessing.model.Order;
import com.example.orderprocessing.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrderMessageListener {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderMessageListener.class);
    
    @Autowired
    private OrderRepository orderRepository;

    @RabbitListener(queues = RabbitMQConfig.ORDER_QUEUE)
    public void processOrder(Order order) {
        logger.info("Processing order: {}", order.getId());
        
        try {
            Thread.sleep(2000);
            
            order.setStatus(Order.OrderStatus.PROCESSING);
            orderRepository.save(order);
            
            logger.info("Order {} processed successfully", order.getId());
            
            Thread.sleep(3000);
            
            order.setStatus(Order.OrderStatus.SHIPPED);
            orderRepository.save(order);
            
            logger.info("Order {} shipped", order.getId());

            Thread.sleep(3000);
            
            order.setStatus(Order.OrderStatus.DELIVERED);
            orderRepository.save(order);

            logger.info("Order {} delivered", order.getId());

        } catch (InterruptedException e) {
            logger.error("Error processing order {}: {}", order.getId(), e.getMessage());
            order.setStatus(Order.OrderStatus.CANCELLED);
            orderRepository.save(order);
        }
    }
}