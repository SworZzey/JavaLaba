package com.sworzzey.storecatalog.service;

import com.sworzzey.storecatalog.serialization.*;
import com.sworzzey.storecatalog.structure.ProductStore;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class CatalogFileService {
    private final CatalogService catalogService;

    public CatalogFileService(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    private Serializer getSerializer(String format) {
        if (format == null) {
            throw new IllegalArgumentException("не указан формат");
        }
        if ("json".equalsIgnoreCase(format)) {
            return new JsonSerializer();
        }
        else if ("bin".equalsIgnoreCase(format)) {
            return new BinarySerializer();
        }
        else {
            throw new IllegalArgumentException("Поддерживаются только json и bin");
        }
    }

    public byte[] exportCatalog(String format) throws IOException {
        Serializer serializer = getSerializer(format);
        CatalogData data = catalogService.exportData();
        File file = File.createTempFile("catalog-", "." + serializer.format());
        try {
            serializer.save(data, file.toPath());
            return Files.readAllBytes(file.toPath());
        } catch (IOException e) {
            throw new IOException("Не удалось сохранить данные", e);
        } finally {
            Files.deleteIfExists(file.toPath());
        }
    }

    public void importCatalog(String format, byte[] bytes) throws IOException {
        if (bytes == null || bytes.length == 0) {
            throw new IllegalArgumentException("Файл отсутствует или пуст");
        }
        Serializer serializer = getSerializer(format);
        File file = File.createTempFile("catalog-", "." + serializer.format());
        try {
            Files.write(file.toPath(), bytes);
            ProductStore newStore = readStore(serializer, file.toPath());
            catalogService.replaceStorage(newStore);
        } catch (VersionTooNewException e) {
          throw e;
        } catch (IOException e) {
            throw new IOException("Ошибка при импорте файла", e);
        } finally {
            Files.deleteIfExists(file.toPath());
        }
    }

    private ProductStore readStore(Serializer serializer, Path path) throws IOException {
        try {
            CatalogData data = serializer.load(path);
            CatalogMigrator.migrateToCurrent(data);
            return CatalogService.createStore(data);
        } catch (VersionTooNewException e) {
            throw e;
        } catch (IOException e) {
            throw new InvalidCatalogFileException("Некорректный файл каталога", e);
        }
    }

}
