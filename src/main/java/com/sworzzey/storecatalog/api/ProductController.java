package com.sworzzey.storecatalog.api;

import com.sworzzey.storecatalog.dto.ProductDto;
import com.sworzzey.storecatalog.dto.ProductMapper;
import com.sworzzey.storecatalog.model.Product;
import com.sworzzey.storecatalog.service.CatalogService;
import com.sworzzey.storecatalog.structure.NodeFillStats;
import com.sworzzey.storecatalog.structure.NodeView;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final CatalogService service;
    public ProductController(CatalogService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProductDto> getAll (@RequestParam(name = "name", required = false) String name, @RequestParam(name = "category", required = false) String category, @RequestParam(name = "minPrice", required = false) Double minPrice, @RequestParam(name = "maxPrice", required = false) Double maxPrice) {
        List<Product> allProducts = service.getFiltered(name, category, minPrice, maxPrice);
        List<ProductDto> convertedProducts = new ArrayList<>();
        for (int i = 0; i < allProducts.size(); i++) {
            convertedProducts.add(ProductMapper.toDto(allProducts.get(i)));
        }
        return convertedProducts;
    }

    @GetMapping("/{article}")
    public ProductDto getByArticle(@PathVariable("article") long article) {
        Product product = service.find(article);
        if (product == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Товар не найден");
        }
        return ProductMapper.toDto(product);
    }


    @PostMapping
    public ResponseEntity<ProductDto> create(@RequestBody ProductDto productDto) {
        Product product = ProductMapper.toProduct(productDto);
        if (!service.add(product)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Товар с таким артикулом уже существует");
        }
        URI uri = URI.create("/api/products/" + String.valueOf(product.getArticle()));
        return ResponseEntity.created(uri).body(ProductMapper.toDto(product));
    }

    @DeleteMapping("/{article}")
    public ResponseEntity<Void> delete(@PathVariable("article") long article) {
        if (!service.remove(article)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Товар не найден");
        }
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{article}")
    public ProductDto update(@PathVariable("article") long article, @RequestBody ProductDto productDto) {
        Product product = ProductMapper.toProduct(productDto);
        if (article != product.getArticle()) {
            throw new IllegalArgumentException("Артикул в адресе и теле запроса должен совпадать");
        }
        if (!service.replace(article, product)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Товар не найден");
        }
        return ProductMapper.toDto(product);
    }


    @GetMapping("/range")
    public List<ProductDto> getRange(@RequestParam(name = "from") long from, @RequestParam(name = "to") long to) {
        List<Product> products = service.getRange(from, to);
        List<ProductDto> convertedProducts = new ArrayList<>();
        for (int i = 0; i < products.size(); i++) {
            convertedProducts.add(ProductMapper.toDto(products.get(i)));
        }
        return convertedProducts;
    }


    @GetMapping("/stats")
    public NodeFillStats getStats() {
        return service.getFillStats();
    }


    @GetMapping("/snapshot")
    public NodeView getSnapshot(@RequestParam(name = "maxLevels") int maxLevels) {
        return service.getSnapshot(maxLevels);
    }
}
