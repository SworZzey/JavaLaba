package com.sworzzey.storecatalog.client.api;

import com.sworzzey.storecatalog.client.dto.NodeFillStatsDto;
import com.sworzzey.storecatalog.client.dto.NodeView;
import com.sworzzey.storecatalog.client.dto.ProductDto;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public interface ApiClient {
    public List<ProductDto> getProducts() throws IOException, InterruptedException;
    public ProductDto createProduct(ProductDto productDto) throws IOException, InterruptedException;
    public ProductDto updateProduct(long article, ProductDto productDto) throws IOException, InterruptedException;
    public void deleteProduct(long article) throws IOException, InterruptedException;
    public Optional<ProductDto> findProduct(long article) throws IOException, InterruptedException;
    public NodeFillStatsDto getStats() throws IOException, InterruptedException;
    public byte[] exportCatalog(String format) throws IOException, InterruptedException;
    public void importCatalog(String format, byte[] bytes) throws IOException, InterruptedException;
    public List<ProductDto> getRange(long from, long to) throws IOException, InterruptedException;
    public NodeView getSnapshot(int levels) throws IOException, InterruptedException;
}
