package com.mohsiqba.order.fetcher;

import com.mohsiqba.order.domain.Order;
import com.mohsiqba.order.service.OrderService;
import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsEntityFetcher;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;

import java.util.List;
import java.util.Map;

@DgsComponent
public class OrderFetcher {

    private final OrderService orderService;

    public OrderFetcher(OrderService orderService) {
        this.orderService = orderService;
    }

    @DgsQuery
    public List<Order> orders() {
        return orderService.findAll();
    }

    @DgsQuery
    public Order order(@InputArgument String id) {
        return orderService.findById(id);
    }

    @DgsQuery
    public List<Order> ordersByUser(@InputArgument String userId) {
        return orderService.findByUserId(userId);
    }

    /**
     * Entity fetcher for Order
     * Used when other services reference Order entities
     */
    @DgsEntityFetcher(name = "Order")
    public Order resolveOrder(Map<String, Object> values) {
        System.out.println("📋 Entity fetch for Order: " + values);
        return orderService.findById((String) values.get("id"));
    }
}
