package com.mohsiqba.catalog.domain;

/**
 * ============================================================================
 * CONCEPT: Composite Key for DataLoader
 * ============================================================================
 * 
 * When an entity has a composite @key (like Product with sku + warehouseId),
 * you need a key type for your DataLoader that contains all key fields.
 * 
 * Using a Java record is perfect for this - it provides:
 * - equals() and hashCode() automatically (required for DataLoader)
 * - Immutability
 * - Clean syntax
 * ============================================================================
 */
public record ProductKey(
    String sku,
    String warehouseId
) {}
