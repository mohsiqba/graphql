package com.mohsiqba.order.fetcher;

import com.mohsiqba.order.domain.User;
import com.mohsiqba.order.service.OrderService;
import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsData;
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment;
import com.netflix.graphql.dgs.DgsEntityFetcher;

import java.util.Map;

/**
 * Extending User entity from user-service.
 * Returns a User domain class for proper DGS type resolution.
 */
@DgsComponent
public class UserExtensionFetcher {

    private final OrderService orderService;

    public UserExtensionFetcher(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * Entity fetcher for User (extended type)
     * Returns a User domain class - DGS resolves type by class name
     */
    @DgsEntityFetcher(name = "User")
    public User resolveUser(Map<String, Object> values) {
        System.out.println("👤 User extension entity fetch: " + values);
        return new User(values);
    }

    @DgsData(parentType = "User", field = "totalOrders")
    public Integer totalOrders(DgsDataFetchingEnvironment dfe) {
        User user = dfe.getSource();
        String userId = user.getId();
        
        if (userId == null) return null;
        
        System.out.println("👤 Getting total orders for user: " + userId);
        return orderService.getUserTotalOrders(userId);
    }

    @DgsData(parentType = "User", field = "totalSpent")
    public Double totalSpent(DgsDataFetchingEnvironment dfe) {
        User user = dfe.getSource();
        String userId = user.getId();
        
        if (userId == null) return null;
        
        return orderService.getUserTotalSpent(userId);
    }
}
