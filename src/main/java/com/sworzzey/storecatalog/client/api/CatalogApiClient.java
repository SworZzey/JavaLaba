package com.sworzzey.storecatalog.client.api;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class CatalogApiClient {
    private final HttpClient httpClient;

    public CatalogApiClient(HttpClient httpClient) {
        this.httpClient = httpClient;
    }

    public String getProductsJson() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("http://localhost:8080/api/products")).timeout(Duration.ofSeconds(5)).GET().build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Ошибка получения товаров: HTTP " + response.statusCode());
        }
        return response.body();
    }
}
