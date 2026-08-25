package com.vcarrin87.order.grpc;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.vcarrin87.order.models.OrderItemModel;
import com.vcarrin87.order.models.OrderLineItemModel;
import com.vcarrin87.order.service.OrderService;
import com.vcarrin87.grpc.contracts.order.CreateOrderRequest;
import com.vcarrin87.grpc.contracts.order.CreateOrderResponse;
import com.vcarrin87.grpc.contracts.order.DeleteOrderRequest;
import com.vcarrin87.grpc.contracts.order.DeleteOrderResponse;
import com.vcarrin87.grpc.contracts.order.CreateOrderLineItemRequest;
import com.vcarrin87.grpc.contracts.order.CreateOrderLineItemResponse;
import com.vcarrin87.grpc.contracts.order.GetOrderRequest;
import com.vcarrin87.grpc.contracts.order.GetOrderResponse;
import com.vcarrin87.grpc.contracts.order.ListOrderItemsByOrderRequest;
import com.vcarrin87.grpc.contracts.order.ListOrderItemsByProductRequest;
import com.vcarrin87.grpc.contracts.order.ListOrderItemsResponse;
import com.vcarrin87.grpc.contracts.order.ListOrdersByCustomerRequest;
import com.vcarrin87.grpc.contracts.order.ListOrdersByCustomerResponse;
import com.vcarrin87.grpc.contracts.order.Order;
import com.vcarrin87.grpc.contracts.order.OrderServiceGrpc;

import io.grpc.stub.StreamObserver;
import com.google.protobuf.Empty;

@Component
public class OrderGrpcEndpoint extends OrderServiceGrpc.OrderServiceImplBase {

    private final OrderService orderService;

    public OrderGrpcEndpoint(OrderService orderService) {
        this.orderService = orderService;
    }

    @Override
    public void getOrder(GetOrderRequest request, StreamObserver<GetOrderResponse> responseObserver) {
        UUID orderId = UUID.fromString(request.getOrderId());
        OrderItemModel order = orderService.getOrderById(orderId);
        Order found = order == null ? null : toProto(order);
        GetOrderResponse response = found == null ? GetOrderResponse.newBuilder().build() : GetOrderResponse.newBuilder().setOrder(found).build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void listOrdersByCustomer(ListOrdersByCustomerRequest request, StreamObserver<ListOrdersByCustomerResponse> responseObserver) {
        ListOrdersByCustomerResponse.Builder builder = ListOrdersByCustomerResponse.newBuilder();
        orderService.listOrdersForCustomer(UUID.fromString(request.getCustomerId())).forEach(item -> builder.addOrders(toProto(item)));
        responseObserver.onNext(builder.build());
        responseObserver.onCompleted();
    }

    @Override
    public void createOrder(CreateOrderRequest request, StreamObserver<CreateOrderResponse> responseObserver) {
        OrderItemModel created = orderService.createOrder(fromProto(request.getOrder()));
        responseObserver.onNext(CreateOrderResponse.newBuilder().setOrder(toProto(created)).build());
        responseObserver.onCompleted();
    }

    @Override
    public void deleteOrder(DeleteOrderRequest request, StreamObserver<DeleteOrderResponse> responseObserver) {
        boolean deleted = orderService.deleteOrder(UUID.fromString(request.getOrderId()), UUID.fromString(request.getCustomerId()));
        responseObserver.onNext(DeleteOrderResponse.newBuilder().setDeleted(deleted).build());
        responseObserver.onCompleted();
    }

    @Override
    public void createOrderLineItem(CreateOrderLineItemRequest request, StreamObserver<CreateOrderLineItemResponse> responseObserver) {
        OrderLineItemModel created = orderService.createOrderLineItem(fromProto(request.getOrderItem()));
        responseObserver.onNext(CreateOrderLineItemResponse.newBuilder().setOrderItem(toProto(created)).build());
        responseObserver.onCompleted();
    }

    @Override
    public void listOrderItems(Empty request, StreamObserver<ListOrderItemsResponse> responseObserver) {
        responseObserver.onNext(toListResponse(orderService.listOrderItems()));
        responseObserver.onCompleted();
    }

    @Override
    public void listOrderItemsByOrder(ListOrderItemsByOrderRequest request, StreamObserver<ListOrderItemsResponse> responseObserver) {
        responseObserver.onNext(toListResponse(orderService.listOrderItemsByOrder(UUID.fromString(request.getOrderId()))));
        responseObserver.onCompleted();
    }

    @Override
    public void listOrderItemsByProduct(ListOrderItemsByProductRequest request, StreamObserver<ListOrderItemsResponse> responseObserver) {
        responseObserver.onNext(toListResponse(orderService.listOrderItemsByProduct(UUID.fromString(request.getProductId()))));
        responseObserver.onCompleted();
    }

    private static Order toProto(OrderItemModel item) {
        Order.Builder builder = Order.newBuilder()
                .setOrderId(item.getOrderId().toString())
                .setCustomerId(item.getCustomerId())
                .setOrderStatus(defaultString(item.getOrderStatus()));
        if (item.getDeliveryDate() != null) {
            builder.setDeliveryDate(item.getDeliveryDate().toString());
        }
        if (item.getCreatedAt() != null) {
            builder.setCreatedAt(item.getCreatedAt().toString());
        }
        return builder.build();
    }

    private static OrderItemModel fromProto(Order order) {
        return OrderItemModel.builder()
                .orderId(order.getOrderId().isBlank() ? null : UUID.fromString(order.getOrderId()))
                .customerId(order.getCustomerId())
                .orderStatus(order.getOrderStatus())
                .deliveryDate(order.getDeliveryDate().isBlank() ? null : Instant.parse(order.getDeliveryDate()))
                .createdAt(order.getCreatedAt().isBlank() ? null : Instant.parse(order.getCreatedAt()))
                .build();
    }

    private static com.vcarrin87.grpc.contracts.order.OrderLineItem toProto(OrderLineItemModel item) {
        return com.vcarrin87.grpc.contracts.order.OrderLineItem.newBuilder()
                .setPKey(defaultString(item.getPKey()))
                .setSKey(defaultString(item.getSKey()))
                .setEntityType(defaultString(item.getEntityType()))
                .setOrderItemId(item.getOrderItemId() == null ? "" : item.getOrderItemId().toString())
                .setOrderId(item.getOrderId() == null ? "" : item.getOrderId().toString())
                .setProductId(item.getProductId() == null ? "" : item.getProductId().toString())
                .setQuantity(item.getQuantity() == null ? 0 : item.getQuantity())
                .setPrice(item.getPrice() == null ? 0 : item.getPrice().doubleValue())
                .build();
    }

    private static OrderLineItemModel fromProto(com.vcarrin87.grpc.contracts.order.OrderLineItem item) {
        return OrderLineItemModel.builder()
                .pKey(item.getPKey())
                .sKey(item.getSKey())
                .entityType(item.getEntityType())
                .orderItemId(item.getOrderItemId().isBlank() ? null : UUID.fromString(item.getOrderItemId()))
                .orderId(item.getOrderId().isBlank() ? null : UUID.fromString(item.getOrderId()))
                .productId(item.getProductId().isBlank() ? null : UUID.fromString(item.getProductId()))
                .quantity(item.getQuantity())
                .price(java.math.BigDecimal.valueOf(item.getPrice()))
                .build();
    }

    private static ListOrderItemsResponse toListResponse(java.util.List<OrderLineItemModel> items) {
        ListOrderItemsResponse.Builder builder = ListOrderItemsResponse.newBuilder();
        items.forEach(item -> builder.addOrderItems(toProto(item)));
        return builder.build();
    }

    private static String defaultString(String value) {
        return value == null ? "" : value;
    }
}