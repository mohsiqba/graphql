package com.mohsiqba.order.domain;

import java.util.Map;

/**
 * User entity for federation purposes.
 * This class represents the User type as extended by order-service.
 * DGS uses class name matching for type resolution.
 */
public class User {
    private String id;
    private String name;
    private String email;
    private Integer totalOrders;
    private Double totalSpent;

    public User() {}

    public User(Map<String, Object> values) {
        this.id = (String) values.get("id");
        this.name = (String) values.get("name");
        this.email = (String) values.get("email");
    }

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public Integer getTotalOrders() { return totalOrders; }
    public void setTotalOrders(Integer totalOrders) { this.totalOrders = totalOrders; }
    
    public Double getTotalSpent() { return totalSpent; }
    public void setTotalSpent(Double totalSpent) { this.totalSpent = totalSpent; }
}

