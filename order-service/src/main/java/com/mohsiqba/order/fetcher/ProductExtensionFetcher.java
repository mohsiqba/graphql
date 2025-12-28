package com.mohsiqba.order.fetcher;

import com.mohsiqba.order.domain.Product;
import com.mohsiqba.order.service.OrderService;
import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsData;
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment;
import com.netflix.graphql.dgs.DgsEntityFetcher;

import java.util.Map;

/**
 * Extending Product entity from catalog-service.
 * Returns a Product domain class for proper DGS type resolution.
 */
@DgsComponent
public class ProductExtensionFetcher {

    private final OrderService orderService;

    public ProductExtensionFetcher(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * Entity fetcher for Product (extended type)
     * Returns a Product domain class - DGS resolves type by class name
     */
    @DgsEntityFetcher(name = "Product")
    public Product resolveProduct(Map<String, Object> values) {
        System.out.println("📦 Product extension entity fetch: " + values);
        return new Product(values);
    }

    @DgsData(parentType = "Product", field = "price")
    public Double price(DgsDataFetchingEnvironment dfe) {
        Product product = dfe.getSource();
        String productId = product.getId();
        
        if (productId == null) return null;
        
        System.out.println("💰 [@shareable] Order-service resolving price for: " + productId);
        Double originalPrice = orderService.getProductPrice(productId);
        if (originalPrice != null) {
            return originalPrice * 0.9; // 10% discount
        }
        return null;
    }

    @DgsData(parentType = "Product", field = "stock")
    public Integer stock(DgsDataFetchingEnvironment dfe) {
        Product product = dfe.getSource();
        String productId = product.getId();
        
        if (productId == null) return null;
        
        System.out.println("📊 [@override] Order-service resolving stock for: " + productId);
        return orderService.getRealTimeStock(productId);
    }

    @DgsData(parentType = "Product", field = "shippingEstimate")
    public String shippingEstimate(DgsDataFetchingEnvironment dfe) {
        Product product = dfe.getSource();
        Double weight = product.getWeight();
        
        System.out.println("📦 [@requires] Computing shippingEstimate with weight: " + weight);
        
        if (weight == null) {
            return "Unable to calculate (weight not available)";
        }
        
        return orderService.calculateShippingEstimate(weight);
    }

    @DgsData(parentType = "Product", field = "purchaseCount")
    public Integer purchaseCount(DgsDataFetchingEnvironment dfe) {
        Product product = dfe.getSource();
        String productId = product.getId();
        
        if (productId == null) return null;
        return orderService.getProductPurchaseCount(productId);
    }

    @DgsData(parentType = "Product", field = "lastOrderedAt")
    public String lastOrderedAt(DgsDataFetchingEnvironment dfe) {
        Product product = dfe.getSource();
        String productId = product.getId();
        
        if (productId == null) return null;
        return orderService.getProductLastOrderedAt(productId);
    }
}
