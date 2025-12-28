package com.mohsiqba.catalog.domain;

public record Product(
    String id,
    String sku,
    String warehouseId,
    String name,
    String description,
    double price,
    double weight,
    int stock,
    String categoryId,
    // @inaccessible fields - internal use only
    double internalCostPrice,
    String internalSupplierId
) {}
