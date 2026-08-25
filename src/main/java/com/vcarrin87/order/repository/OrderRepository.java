package com.vcarrin87.order.repository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;

import com.vcarrin87.order.models.OrderItemModel;

import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbIndex;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Expression;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.ScanEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.DescribeTableRequest;
import software.amazon.awssdk.services.dynamodb.model.DescribeTableResponse;

@Repository
public class OrderRepository {

    private static final String ORDER_TABLE = "OrderTable";

    private final DynamoDbEnhancedClient enhancedClient;
    private final DynamoDbClient dynamoDbClient;

    public OrderRepository(DynamoDbEnhancedClient enhancedClient, DynamoDbClient dynamoDbClient) {
        this.enhancedClient = enhancedClient;
        this.dynamoDbClient = dynamoDbClient;
    }

    public List<OrderItemModel> listOrdersForCustomer(String customerId) {
        final String indexName = "CustomerIdIndex";
        if (hasGsi(ORDER_TABLE, indexName)) {
            DynamoDbIndex<OrderItemModel> index = enhancedClient.table(ORDER_TABLE, TableSchema.fromBean(OrderItemModel.class)).index(indexName);
            QueryConditional qc = QueryConditional.keyEqualTo(Key.builder().partitionValue(customerId).build());
            return index.query(QueryEnhancedRequest.builder().queryConditional(qc).build())
                    .stream()
                    .flatMap(page -> page.items().stream())
                    .collect(Collectors.toList());
        }

        DynamoDbTable<OrderItemModel> table = enhancedClient.table(ORDER_TABLE, TableSchema.fromBean(OrderItemModel.class));
        Map<String, AttributeValue> values = Map.of(":customerId", AttributeValue.builder().s(customerId).build());

        Expression filterExpression = Expression.builder()
                .expression("CustomerId = :customerId")
                .expressionValues(values)
                .build();

        ScanEnhancedRequest req = ScanEnhancedRequest.builder().filterExpression(filterExpression).build();
        return table.scan(req).items().stream().collect(Collectors.toList());
    }

    public void saveOrder(OrderItemModel order) {
        DynamoDbTable<OrderItemModel> table = enhancedClient.table(ORDER_TABLE, TableSchema.fromBean(OrderItemModel.class));
        table.putItem(order);
    }

    public OrderItemModel findByOrderId(String orderId) {
        DynamoDbTable<OrderItemModel> table = enhancedClient.table(ORDER_TABLE, TableSchema.fromBean(OrderItemModel.class));
        Map<String, AttributeValue> values = Map.of(":orderId", AttributeValue.builder().s(orderId).build());
        Expression filterExpression = Expression.builder()
                .expression("OrderId = :orderId")
                .expressionValues(values)
                .build();
        ScanEnhancedRequest req = ScanEnhancedRequest.builder().filterExpression(filterExpression).limit(1).build();
        return table.scan(req).items().stream().findFirst().orElse(null);
    }

    public boolean deleteOrder(String customerId, String orderId) {
        DynamoDbTable<OrderItemModel> table = enhancedClient.table(ORDER_TABLE, TableSchema.fromBean(OrderItemModel.class));
        OrderItemModel deleted = table.deleteItem(r -> r.key(Key.builder().partitionValue("CUSTOMER#" + customerId).sortValue("ORDER#" + orderId).build()));
        return deleted != null;
    }

    private boolean hasGsi(String tableName, String indexName) {
        try {
            DescribeTableRequest req = DescribeTableRequest.builder().tableName(tableName).build();
            DescribeTableResponse resp = dynamoDbClient.describeTable(req);
            return resp.table().globalSecondaryIndexes() != null
                    && resp.table().globalSecondaryIndexes().stream().anyMatch(idx -> idx.indexName().equals(indexName));
        } catch (Exception e) {
            return false;
        }
    }
}
