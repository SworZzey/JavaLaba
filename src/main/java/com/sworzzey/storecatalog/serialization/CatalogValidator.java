package com.sworzzey.storecatalog.serialization;

import com.sworzzey.storecatalog.model.WarrantyProduct;

import java.io.IOException;

public class CatalogValidator {
    public static void validate(CatalogData data) throws IOException{
        if (data == null) {
            throw new IOException("Каталог отсутствует");
        }
        int version = data.getSchemaVersion();
        if (version < CatalogData.MIN_SCHEMA_VERSION) {
            throw new IOException("Неподдерживаемая версия");
        }
        if (version > CatalogData.CURRENT_SCHEMA_VERSION) {
            throw new VersionTooNewException("Текущая версия" + version + "Максимально поддерживаемая версия " + CatalogData.CURRENT_SCHEMA_VERSION);
        }
        if (data.getProducts() == null) {
            throw new IOException("Массив товаров отсутствует");
        }
        for (int i = 0; i < data.getProducts().length; i++) {
            if (data.getProducts()[i] == null) {
                throw new IOException("Товар с индексом " + i + " отсутствует");
            }
            if (data.getProducts()[i].getArticle() <= 0) {
                throw new IOException("Артикул должен быть больше 0 " + i);
            }
            if (data.getProducts()[i].getName() == null || data.getProducts()[i].getName().isBlank()) {
                throw new IOException("Товар должен иметь название " + i);
            }
            if (data.getProducts()[i].getCategory() == null || data.getProducts()[i].getCategory().isBlank()) {
                throw new IOException("Товар должен иметь категорию " + i);
            }
            if (data.getProducts()[i].getPrice() < 0 || !Double.isFinite(data.getProducts()[i].getPrice())) {
                throw new IOException("Некорректная цена " + i);
            }
            if (data.getProducts()[i].getStock() < 0) {
                throw new IOException("Остаток должен быть не меньше 0 " + i);
            }
            if (data.getProducts()[i] instanceof WarrantyProduct && ((WarrantyProduct) data.getProducts()[i]).getWarrantyMonths() <= 0) {
                throw new IOException("Гарантия должна быть больше 0 " + i);
            }
            if (version >= 2) {
                if (data.getProducts()[i].getNote() == null) {
                    throw new IOException("Заметка товара с индексом " + i + " отсутствует");
                }
            }
            if (version >= 3) {
                if (data.getProducts()[i].getRating() > 5 || data.getProducts()[i].getRating() < 0) {
                    throw new IOException("Рейтинг товара с индексом " + i + " должен быть от 0 до 5");
                }
            }
        }
    }
}
