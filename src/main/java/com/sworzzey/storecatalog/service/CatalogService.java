package com.sworzzey.storecatalog.service;

import com.sworzzey.storecatalog.model.Product;
import com.sworzzey.storecatalog.serialization.CatalogData;
import com.sworzzey.storecatalog.serialization.CatalogValidator;
import com.sworzzey.storecatalog.structure.*;
import org.springframework.context.ApplicationEventPublisher;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CatalogService {
    private ProductStore storage;
    private final ApplicationEventPublisher publisher;

    public CatalogService(ProductStore storage, ApplicationEventPublisher publisher) {
        this.storage = storage;
        this.publisher = publisher;
    }

    public synchronized boolean add(Product product) {
        boolean res = storage.add(product);
        if (res) {
            notifyChanged();
        }
        return res;
    }

    public synchronized boolean add(Product product, VisitTrace trace) {
        boolean res = storage.add(product, trace);
        if (res) {
            notifyChanged();
        }
        return res;
    }

    public synchronized boolean remove(long article) {
        boolean res = storage.removeByArticle(article);
        if (res) {
            notifyChanged();
        }
        return res;
    }

    public synchronized Product find(long article) {
        return storage.findByArticle(article);
    }

    public synchronized Product find(long article, VisitTrace trace) { return storage.findByArticle(article, trace); }

    public synchronized int size() {
        return storage.size();
    }

    public synchronized void clear() {
        if (storage.size() == 0) {
            return;
        }
        storage.clear();
        notifyChanged();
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
        if (from > to) {
            throw new IllegalArgumentException("Начальный артикул не может быть больше конечного");
        }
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
        if (!foundProduct.isEditable()) {
            throw new ReadOnlyProductException("Товар снят с продажи и недоступен для редактирования");
        }
        if (oldArticle != newProduct.getArticle()) {
            if (storage.findByArticle(newProduct.getArticle()) != null) {
                return false;
            }
        }

        if(storage.removeByArticle(oldArticle)) {
            if (storage.add(newProduct)) {
                notifyChanged();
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
        notifyChanged();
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


    public synchronized List<Product> getFiltered(String name, String category, Double minPrice, Double maxPrice) {
        if (minPrice != null && (minPrice < 0 || !Double.isFinite(minPrice))) {
            throw new IllegalArgumentException("Некорректная цена");
        }
        if (maxPrice != null && (maxPrice < 0 || !Double.isFinite(maxPrice))) {
            throw new IllegalArgumentException("Некорректная цена");
        }
        if (minPrice != null && maxPrice != null && minPrice > maxPrice) {
            throw new IllegalArgumentException("Минимальная цена не может быть больше максимальной");
        }
        List<Product> products = getAllSorted();
        List<Product> resultArray = new ArrayList<>();
        for (int i = 0; i < products.size(); i++) {
            Product currentProduct = products.get(i);
            if (name != null && !name.isBlank() && !currentProduct.getName().toLowerCase(Locale.ROOT).contains(name.toLowerCase(Locale.ROOT))) {
                continue;
            }
            if (category != null && !category.isBlank() && !currentProduct.getCategory().equalsIgnoreCase(category)) {
                continue;
            }
            if (minPrice != null && currentProduct.getPrice() < minPrice) {
                continue;
            }
            if (maxPrice != null && currentProduct.getPrice() > maxPrice) {
                continue;
            }
            resultArray.add(currentProduct);
        }
        return resultArray;
    }


    private void notifyChanged() {
        publisher.publishEvent(new CatalogChangedEvent());
    }
}
