package com.mohsiqba.user.domain;

import java.util.Map;

/**
 * Order entity for federation purposes.
 * This class represents the Order type as extended by user-service.
 * DGS uses class name matching for type resolution.
 */
public class Order {
    private String id;
    private String userId;
    private String status;
    private Boolean isPremiumUserOrder;
    private Address shippingAddress;

    public Order() {}

    public Order(Map<String, Object> values) {
        this.id = (String) values.get("id");
        this.userId = (String) values.get("userId");
        this.status = (String) values.get("status");
    }

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public Boolean getIsPremiumUserOrder() { return isPremiumUserOrder; }
    public void setIsPremiumUserOrder(Boolean isPremiumUserOrder) { this.isPremiumUserOrder = isPremiumUserOrder; }
    
    public Address getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(Address shippingAddress) { this.shippingAddress = shippingAddress; }
}

