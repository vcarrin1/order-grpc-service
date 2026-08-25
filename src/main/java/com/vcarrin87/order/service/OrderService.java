package com.vcarrin87.order.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.vcarrin87.order.models.EntityType;
import com.vcarrin87.order.models.Keys;
import com.vcarrin87.order.models.OrderItemModel;
import com.vcarrin87.order.models.OrderLineItemModel;
import com.vcarrin87.order.repository.OrderItemRepository;
import com.vcarrin87.order.repository.OrderRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    public OrderService(OrderRepository orderRepository, OrderItemRepository orderItemRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    public List<OrderItemModel> listOrdersForCustomer(UUID customerId) {
        return orderRepository.listOrdersForCustomer(customerId.toString());
    }

    public OrderItemModel getOrderById(UUID orderId) {
        return orderRepository.findByOrderId(orderId.toString());
    }

    public OrderItemModel createOrder(OrderItemModel orderInput) {
        UUID orderId = orderInput.getOrderId() != null ? orderInput.getOrderId() : UUID.randomUUID();
        OrderItemModel newOrder = OrderItemModel.builder()
                .pKey(Keys.customerPk(orderInput.getCustomerId()))
                .sKey(Keys.customerOrderSk(orderId.toString()))
                .entityType(EntityType.ORDER.name())
                .orderId(orderId)
                .customerId(orderInput.getCustomerId())
                .orderStatus(orderInput.getOrderStatus())
                .deliveryDate(orderInput.getDeliveryDate())
                .createdAt(orderInput.getCreatedAt() != null ? orderInput.getCreatedAt() : Instant.now())
                .build();
        orderRepository.saveOrder(newOrder);
        return newOrder;
    }

    public boolean deleteOrder(UUID orderId, UUID customerId) {
        return orderRepository.deleteOrder(customerId.toString(), orderId.toString());
    }

    public OrderLineItemModel createOrderLineItem(OrderLineItemModel orderItemInput) {
        UUID orderItemId = orderItemInput.getOrderItemId() != null
                ? orderItemInput.getOrderItemId()
                : UUID.randomUUID();
        OrderLineItemModel newOrderItemModel = OrderLineItemModel.builder()
                .pKey(Keys.orderPk(orderItemInput.getOrderId().toString()))
                .sKey(Keys.orderItemSk(orderItemId.toString()))
                .entityType(EntityType.ORDER_ITEM.name())
                .orderItemId(orderItemId)
                .orderId(orderItemInput.getOrderId())
                .productId(orderItemInput.getProductId())
                .quantity(orderItemInput.getQuantity())
                .price(orderItemInput.getPrice())
                .build();
        orderItemRepository.save(newOrderItemModel);
        return newOrderItemModel;
    }

    public List<OrderLineItemModel> listOrderItems() {
        return orderItemRepository.findAll();
    }

    public List<OrderLineItemModel> listOrderItemsByOrder(UUID orderId) {
        return orderItemRepository.findByOrderId(orderId);
    }

    public List<OrderLineItemModel> listOrderItemsByProduct(UUID productId) {
        return orderItemRepository.findByProductId(productId);
    }
}
