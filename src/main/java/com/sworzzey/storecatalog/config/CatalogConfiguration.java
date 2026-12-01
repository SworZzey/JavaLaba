package com.sworzzey.storecatalog.config;

import com.sworzzey.storecatalog.service.CatalogService;
import com.sworzzey.storecatalog.structure.BTreeProductStore;
import com.sworzzey.storecatalog.structure.ProductStore;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CatalogConfiguration {
    @Bean
    public ProductStore productStore() {
        return new BTreeProductStore();
    }

    @Bean
    public CatalogService catalogService(ProductStore store, ApplicationEventPublisher publisher) {
        return new CatalogService(store, publisher);
    }
}
