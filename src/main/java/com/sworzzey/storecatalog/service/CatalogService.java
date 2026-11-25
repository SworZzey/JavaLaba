package com.sworzzey.storecatalog.service;

import com.sworzzey.storecatalog.model.Product;
import com.sworzzey.storecatalog.serialization.CatalogData;
import com.sworzzey.storecatalog.serialization.CatalogValidator;
import com.sworzzey.storecatalog.structure.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CatalogService {
    private ProductStore storage;

    public CatalogService(ProductStore storage) {
        this.storage = storage;
    }

    public synchronized boolean add(Product product) {
        return storage.add(product);
    }

    public synchronized boolean add(Product product, VisitTrace trace) { return storage.add(product, trace); }

    public synchronized boolean remove(long article) {
        return storage.removeByArticle(article);
    }

    public synchronized Product find(long article) {
        return storage.findByArticle(article);
    }

    public synchronized Product find(long article, VisitTrace trace) { return storage.findByArticle(article, trace); }

    public synchronized int size() {
        return storage.size();
    }

    public synchronized void clear() {
        storage.clear();
    }

    public synchronized NodeFillStats getFillStats() {
        return storage.getFillStats();
    }

    public synchronized List<Product> getAllSorted() {
        List<Product> sortedProducts = new ArrayList<Product>();
        storage.forEach(product -> sortedProducts.add(product));
        final List<Product> copy = List.copyOf(sortedProducts);
        return copy;
    }


    public synchronized List<Product> getRange(long from, long to) {
        List<Product> productRange = new ArrayList<Product>();
        storage.forEachInRange(from, to, product -> productRange.add(product));
        final List<Product> copy = List.copyOf(productRange);
        return copy;
    }

    public synchronized boolean replace(long oldArticle, Product newProduct) {
        Product foundProduct = storage.findByArticle(oldArticle);

        if (newProduct == null) {
            return false;
        }
        if (foundProduct == null) {
            return false;
        }
        if (oldArticle != newProduct.getArticle()) {
            if (storage.findByArticle(newProduct.getArticle()) != null) {
                return false;
            }
        }

        if(storage.removeByArticle(oldArticle)) {
            if (storage.add(newProduct)) {
                return true;
            } else {
                storage.add(foundProduct);
                return false;
            }
        } else {
            return false;
        }
    }


    public synchronized void replaceStorage(ProductStore newStorage) {
        if (newStorage == null) {
            throw new IllegalArgumentException("Передан null");
        }
        storage = newStorage;
    }

    public synchronized NodeView getSnapshot(int maxLevels) {
        return storage.snapshot(maxLevels);
    }


    //экспортируем данные из дерева для сериализации
    public synchronized CatalogData exportData() {
        List<Product> exportedData = getAllSorted();
        Product[] products = exportedData.toArray(new Product[0]);
        return new CatalogData(CatalogData.CURRENT_SCHEMA_VERSION, products);
    }


    //строит дерево из загруженных данных
    public static ProductStore createStore(CatalogData data) throws IOException {
        CatalogValidator.validate(data);
        ProductStore newTree = new BTreeProductStore();
        for (int i = 0; i < data.getProducts().length; i++) {
            if (data.getProducts()[i] == null) {
                throw new IOException("Продукт отсутствует");
            }
            if(!newTree.add(data.getProducts()[i])) {
                throw new IOException("Повторяющийся артикул" + data.getProducts()[i].getArticle());
            }
        }
        return newTree;
    }
}
