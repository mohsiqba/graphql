package com.mohsiqba.user.fetcher;

import com.mohsiqba.user.domain.Address;
import com.mohsiqba.user.domain.Order;
import com.mohsiqba.user.service.UserService;
import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsData;
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment;
import com.netflix.graphql.dgs.DgsEntityFetcher;

import java.util.Map;

/**
 * Extending Order entity from order-service.
 * Returns an Order domain class for proper DGS type resolution.
 */
@DgsComponent
public class OrderExtensionFetcher {

    private final UserService userService;

    public OrderExtensionFetcher(UserService userService) {
        this.userService = userService;
    }

    /**
     * Entity fetcher for Order (extended type)
     * Returns an Order domain class - DGS resolves type by class name
     */
    @DgsEntityFetcher(name = "Order")
    public Order resolveOrder(Map<String, Object> values) {
        System.out.println("📋 Order extension entity fetch: " + values);
        return new Order(values);
    }

    /**
     * Custom field: Is this order from a premium user?
     */
    @DgsData(parentType = "Order", field = "isPremiumUserOrder")
    public Boolean isPremiumUserOrder(DgsDataFetchingEnvironment dfe) {
        Order order = dfe.getSource();
        System.out.println("📋 Checking premium status for order: " + order.getId());
        
        String userId = order.getUserId();
        if (userId != null) {
            return userService.isPremiumUser(userId);
        }
        
        return null;
    }

    /**
     * Custom field: Shipping address for this order
     */
    @DgsData(parentType = "Order", field = "shippingAddress")
    public Address shippingAddress(DgsDataFetchingEnvironment dfe) {
        Order order = dfe.getSource();
        
        String userId = order.getUserId();
        if (userId != null) {
            return userService.getShippingAddress(userId);
        }
        
        return null;
    }
}
