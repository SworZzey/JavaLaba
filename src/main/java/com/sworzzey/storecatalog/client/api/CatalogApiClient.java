package com.sworzzey.storecatalog.client.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sworzzey.storecatalog.client.dto.NodeFillStatsDto;
import com.sworzzey.storecatalog.client.dto.NodeView;
import com.sworzzey.storecatalog.client.dto.ProductDto;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class CatalogApiClient implements ApiClient{
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public CatalogApiClient(HttpClient httpClient, ObjectMapper objectMapper) {
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<ProductDto> getProducts() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:8080/api/products")).timeout(Duration.ofSeconds(5)).GET().build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Ошибка получения товаров: HTTP " + response.statusCode());
        }
        return objectMapper.readValue(
                response.body(),
                new TypeReference<List<ProductDto>>() {}
        );
    }

    @Override
    public ProductDto createProduct(ProductDto productDto) throws IOException, InterruptedException {
        String convertedProduct = objectMapper.writeValueAsString(productDto);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:8080/api/products")).timeout(Duration.ofSeconds(5)).POST(HttpRequest.BodyPublishers.ofString(convertedProduct)).header("Content-Type", "application/json").build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 201) {
            throw new IOException("Не удалось добавить товар " + response.statusCode() + response.body());
        } else {
            return objectMapper.readValue(response.body(), ProductDto.class);
        }
    }


    @Override
    public ProductDto updateProduct(long article, ProductDto productDto) throws IOException, InterruptedException {
        String convertedProduct = objectMapper.writeValueAsString(productDto);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:8080/api/products/"+article)).timeout(Duration.ofSeconds(5)).PUT(HttpRequest.BodyPublishers.ofString(convertedProduct)).header("Content-Type", "application/json").build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Не удалось изменить товар " + response.statusCode() + response.body());
        } else {
            return objectMapper.readValue(response.body(), ProductDto.class);
        }
    }

    @Override
    public void deleteProduct(long article) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:8080/api/products/"+article)).timeout(Duration.ofSeconds(5)).DELETE().build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 204) {
            throw new IOException("Не удалось удалить товар " + response.statusCode() + response.body());
        }
    }


    @Override
    public Optional<ProductDto> findProduct(long article) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:8080/api/products/"+article)).timeout(Duration.ofSeconds(5)).GET().build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 200) {
            ProductDto product = objectMapper.readValue(response.body(), ProductDto.class);
            return Optional.of(product);
        } else if (response.statusCode() == 404) {
            return Optional.empty();
        } else {
            throw new IOException("Не удалось получить товар " + response.statusCode() + response.body());
        }
    }


    @Override
    public NodeFillStatsDto getStats() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:8080/api/products/stats")).timeout(Duration.ofSeconds(5)).GET().build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), NodeFillStatsDto.class);
        } else {
            throw new IOException("Не удалось получить статистику " + response.statusCode() + response.body());
        }
    }


    @Override
    public byte[] exportCatalog(String format) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:8080/api/export?format="+format)).timeout(Duration.ofSeconds(5)).POST(HttpRequest.BodyPublishers.noBody()).build();
        HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
        if (response.statusCode() == 200) {
            return response.body();
        } else {
            throw new IOException("Не удалось экспортировать каталог " + response.statusCode() + new String(response.body(), StandardCharsets.UTF_8));
        }
    }


    @Override
    public void importCatalog(String format, byte[] bytes) throws IOException, InterruptedException {
        String boundary = UUID.randomUUID().toString();

        String prefix = "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"file\"; filename=\"catalog."
                + format + "\"\r\n"
                + "Content-Type: application/octet-stream\r\n\r\n";

        String suffix = "\r\n--" + boundary + "--\r\n";


        HttpRequest.BodyPublisher body = HttpRequest.BodyPublishers.concat(
                HttpRequest.BodyPublishers.ofString(prefix, StandardCharsets.UTF_8),
                HttpRequest.BodyPublishers.ofByteArray(bytes),
                HttpRequest.BodyPublishers.ofString(suffix, StandardCharsets.UTF_8)
        );

        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:8080/api/import?format="+format)).timeout(Duration.ofSeconds(5)).header("Content-Type", "multipart/form-data; boundary=" + boundary).POST(body).build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 204) {
            throw new IOException("Не удалось импортировать файл " + response.statusCode() + response.body());
        }
    }


    @Override
    public List<ProductDto> getRange(long from, long to) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:8080/api/products/range?from="+from+"&to="+to)).timeout(Duration.ofSeconds(5)).GET().build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), new TypeReference<List<ProductDto>>() {});
        } else {
            throw new IOException("Не удалось получить продукты " + response.statusCode() + response.body());
        }
    }


    @Override
    public NodeView getSnapshot(int levels) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:8080/api/products/snapshot?maxLevels="+levels)).timeout(Duration.ofSeconds(5)).GET().build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), NodeView.class);
        } else {
            throw new IOException("Не удалось получить рисунок дерева " + response.statusCode() + response.body());
        }
    }
}
