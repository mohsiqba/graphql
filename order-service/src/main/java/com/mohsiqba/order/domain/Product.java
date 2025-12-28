package com.mohsiqba.order.domain;

import java.util.Map;

/**
 * Product entity for federation purposes.
 * This class represents the Product type as extended by order-service.
 * DGS uses class name matching for type resolution.
 */
public class Product {
    private String id;
    private String sku;
    private String warehouseId;
    private Double weight;
    private Double price;
    private Integer stock;
    private String shippingEstimate;
    private Integer purchaseCount;
    private String lastOrderedAt;

    public Product() {}

    public Product(Map<String, Object> values) {
        this.id = (String) values.get("id");
        this.sku = (String) values.get("sku");
        this.warehouseId = (String) values.get("warehouseId");
        Object weightObj = values.get("weight");
        this.weight = weightObj != null ? ((Number) weightObj).doubleValue() : null;
        Object priceObj = values.get("price");
        this.price = priceObj != null ? ((Number) priceObj).doubleValue() : null;
    }

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    
    public String getWarehouseId() { return warehouseId; }
    public void setWarehouseId(String warehouseId) { this.warehouseId = warehouseId; }
    
    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }
    
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    
    public String getShippingEstimate() { return shippingEstimate; }
    public void setShippingEstimate(String shippingEstimate) { this.shippingEstimate = shippingEstimate; }
    
    public Integer getPurchaseCount() { return purchaseCount; }
    public void setPurchaseCount(Integer purchaseCount) { this.purchaseCount = purchaseCount; }
    
    public String getLastOrderedAt() { return lastOrderedAt; }
    public void setLastOrderedAt(String lastOrderedAt) { this.lastOrderedAt = lastOrderedAt; }
}

