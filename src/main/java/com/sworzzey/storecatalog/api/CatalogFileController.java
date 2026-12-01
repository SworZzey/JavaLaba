package com.sworzzey.storecatalog.api;

import com.sworzzey.storecatalog.service.CatalogFileService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api")
public class CatalogFileController {
    private final CatalogFileService fileService;

    public CatalogFileController(CatalogFileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping("/export")
    public ResponseEntity<byte[]> exportCatalog(@RequestParam(name = "format") String format) throws IOException {
        byte[] bytes = fileService.exportCatalog(format);
        MediaType contentType;
        String fileName;
        if (format.equalsIgnoreCase("json")) {
            contentType = MediaType.APPLICATION_JSON;
            fileName = "catalog.json";
        } else {
            contentType = MediaType.APPLICATION_OCTET_STREAM;
            fileName = "catalog.bin";
        }
        return ResponseEntity.ok().contentType(contentType).header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(fileName).build().toString()).body(bytes);
    }

    @PostMapping(
            value = "/import",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<Void> importCatalog(@RequestParam(name = "format") String format, @RequestPart(name = "file") MultipartFile file) throws IOException {
        byte[] bytes = file.getBytes();
        fileService.importCatalog(format, bytes);
        return ResponseEntity.noContent().build();
    }
}
