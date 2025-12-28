package com.mohsiqba.catalog.domain;

public record Warehouse(
    String id,
    String code,
    String name,
    String location,
    int capacity
) {}
