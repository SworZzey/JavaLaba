package com.sworzzey.storecatalog.dto;

import com.sworzzey.storecatalog.model.DiscontinuedProduct;
import com.sworzzey.storecatalog.model.Product;
import com.sworzzey.storecatalog.model.WarrantyProduct;

import static com.sworzzey.storecatalog.dto.ProductType.*;

public class ProductMapper {
    public static ProductDto toDto(Product product) {
        if (product instanceof WarrantyProduct) {
            return new ProductDto(WARRANTY, product.getArticle(), product.getName(), product.getCategory(), product.getPrice(), product.getStock(), ((WarrantyProduct) product).getWarrantyMonths(), product.getNote(), product.getRating());
        }
        else if (product instanceof DiscontinuedProduct) {
            return new ProductDto(DISCONTINUED, product.getArticle(), product.getName(), product.getCategory(), product.getPrice(), product.getStock(), null, product.getNote(), product.getRating());
        }
        else {
            return new ProductDto(PRODUCT, product.getArticle(), product.getName(), product.getCategory(), product.getPrice(), product.getStock(), null, product.getNote(), product.getRating());
        }
    }


    public static Product toProduct(ProductDto productDto) {
        if (productDto == null) {
            throw new IllegalArgumentException("Отсутствует продукт");
        }
        if (productDto.type() == null || productDto.article() == null || productDto.name() == null || productDto.category() == null || productDto.price() == null || productDto.stock() == null ) {
            throw new IllegalArgumentException("Поля не могут быть null");
        }
        if (productDto.type() == WARRANTY && (productDto.warrantyMonths() == null || productDto.warrantyMonths() <= 0)) {
            throw new IllegalArgumentException("Срок гарантии обязателен и должен быть больше 0");
        }
        if (productDto.article() <= 0) {
            throw new IllegalArgumentException("Артикул должен быть больше 0");
        }
        if (productDto.name().isBlank()) {
            throw new IllegalArgumentException("Имя отсутствует");
        }
        if (productDto.category().isBlank()) {
            throw new IllegalArgumentException("Категория отсутствует");
        }
        if (productDto.price() < 0 || !Double.isFinite(productDto.price())) {
            throw new IllegalArgumentException("Некорректная цена");
        }
        if (productDto.stock() < 0) {
            throw new IllegalArgumentException("Отрицательный остаток товаров");
        }
        Product product = switch (productDto.type()) {
            case WARRANTY -> new WarrantyProduct(productDto.article(), productDto.name(), productDto.category(), productDto.price(), productDto.stock(), productDto.warrantyMonths());
            case DISCONTINUED -> new DiscontinuedProduct(productDto.article(), productDto.name(), productDto.category(), productDto.price(), productDto.stock());
            case PRODUCT -> new Product(productDto.article(), productDto.name(), productDto.category(), productDto.price(), productDto.stock());
        };
        if (productDto.note() != null) {
            product.setNote(productDto.note());
        } else {
            product.setNote("");
        }

        if (productDto.rating() != null) {
            product.setRating(productDto.rating());
        } else {
            product.setRating(0);
        }
        return product;
    }
}
