package com.mohsiqba.order.domain;

import java.util.List;

public record Order(
    String id,
    String userId,
    List<OrderItem> items,
    double totalAmount,
    OrderStatus status,
    String createdAt
) {}
