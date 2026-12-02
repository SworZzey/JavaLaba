package com.sworzzey.storecatalog.client.dto;

public record ProductDto(ProductType type, Long article, String name, String category, Double price, Integer stock, Integer warrantyMonths, String note, Integer rating) {
}
