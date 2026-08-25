package com.vcarrin87.order.repository;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;

import com.vcarrin87.order.models.OrderLineItemModel;

import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Expression;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.ScanEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

@Repository
public class OrderItemRepository {

    private static final String ORDER_LINE_TABLE = "OrderLineTable";

    private final DynamoDbEnhancedClient enhancedClient;

    public OrderItemRepository(DynamoDbEnhancedClient enhancedClient) {
        this.enhancedClient = enhancedClient;
    }

    public void save(OrderLineItemModel orderItem) {
        DynamoDbTable<OrderLineItemModel> table = enhancedClient.table(ORDER_LINE_TABLE, TableSchema.fromBean(OrderLineItemModel.class));
        table.putItem(orderItem);
    }

    public List<OrderLineItemModel> findAll() {
        DynamoDbTable<OrderLineItemModel> table = enhancedClient.table(ORDER_LINE_TABLE, TableSchema.fromBean(OrderLineItemModel.class));
        return table.scan().items().stream().collect(Collectors.toList());
    }

    public List<OrderLineItemModel> findByOrderId(UUID orderId) {
        DynamoDbTable<OrderLineItemModel> table = enhancedClient.table(ORDER_LINE_TABLE, TableSchema.fromBean(OrderLineItemModel.class));

        Map<String, AttributeValue> values = Map.of(
                ":orderId", AttributeValue.builder().s(orderId.toString()).build());

        Expression filterExpression = Expression.builder()
                .expression("OrderId = :orderId")
                .expressionValues(values)
                .build();

        ScanEnhancedRequest req = ScanEnhancedRequest.builder()
                .filterExpression(filterExpression)
                .build();

        return table.scan(req).items().stream().collect(Collectors.toList());
    }

    public List<OrderLineItemModel> findByProductId(UUID productId) {
        DynamoDbTable<OrderLineItemModel> table = enhancedClient.table(ORDER_LINE_TABLE, TableSchema.fromBean(OrderLineItemModel.class));

        Map<String, AttributeValue> values = Map.of(
                ":productId", AttributeValue.builder().s(productId.toString()).build());

        Expression filterExpression = Expression.builder()
                .expression("ProductId = :productId")
                .expressionValues(values)
                .build();

        ScanEnhancedRequest req = ScanEnhancedRequest.builder()
                .filterExpression(filterExpression)
                .build();

        return table.scan(req).items().stream().collect(Collectors.toList());
    }

    public void deleteOrderItemByProductId(UUID productId) {
        DynamoDbTable<OrderLineItemModel> table = enhancedClient.table(ORDER_LINE_TABLE, TableSchema.fromBean(OrderLineItemModel.class));
        List<OrderLineItemModel> items = findByProductId(productId);
        for (OrderLineItemModel item : items) {
            table.deleteItem(item);
        }
    }
}