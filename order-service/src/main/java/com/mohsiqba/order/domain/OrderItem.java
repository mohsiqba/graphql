package com.mohsiqba.order.domain;

public record OrderItem(
    String id,
    String productId,
    String sku,
    String warehouseId,
    int quantity,
    double unitPrice
) {}
