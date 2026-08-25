# order-grpc-service

This module is the order domain gRPC service for the application.

## What it is

`order-grpc-service` is a Spring Boot gRPC service that manages customer orders and order line items. It stores and retrieves order data in DynamoDB and exposes that functionality through a typed gRPC API.

The service listens on port `50052` and is called by the GraphQL gateway when order data is requested or updated.

## What it solves

This service solves the central problem of owning the order lifecycle as a standalone business domain.

It handles:

- creating and fetching customer orders
- listing orders for a customer
- creating order line items
- listing order items by order or by product
- deleting orders

This isolates order management from the GraphQL layer and makes the behavior available to downstream services and clients in a consistent, contract-based way.

## Typical responsibilities

The order service owns:

- customer order records
- order item detail records
- order status tracking
- customer-order relationship mapping in DynamoDB

## Key classes

- `OrderGrpcEndpoint` — implements the order gRPC contract
- `OrderService` — order lifecycle business logic
- `OrderRepository` and `OrderItemRepository` — DynamoDB access for orders and order items

## Local usage

```bash
mvn spring-boot:run
```

This service is part of the distributed domain architecture and works alongside the product, payment, inventory, and customer services.
