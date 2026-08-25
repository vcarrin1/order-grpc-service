package com.vcarrin87.order.models;

public final class Keys {
    private Keys() {}

    public static String customerPk(String customerId) {
        return "CUSTOMER#" + customerId;
    }

    public static String customerOrderSk(String orderId) {
        return "ORDER#" + orderId;
    }

    public static String orderPk(String orderId) {
        return "ORDER#" + orderId;
    }

    public static String orderItemSk(String orderItemId) {
        return "ITEM#" + orderItemId;
    }
}
