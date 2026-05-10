package com.gymtracker.service.impl;

import com.gymtracker.service.FileStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.*;
import java.util.UUID;

@Service
@ConditionalOnProperty(name = "app.storage.type", havingValue = "local", matchIfMissing = true)
public class LocalFileStorageServiceImpl implements FileStorageService {

    private static final Logger log = LoggerFactory.getLogger(LocalFileStorageServiceImpl.class);

    private final Path basePath;

    public LocalFileStorageServiceImpl(@Value("${app.storage.local-path:./data/files}") String localPath) {
        this.basePath = Paths.get(localPath).toAbsolutePath().normalize();
        try {
            Files.createDirectories(basePath);
        } catch (IOException e) {
            throw new RuntimeException("Cannot create storage directory: " + basePath, e);
        }
        log.info("Local file storage initialized at: {}", basePath);
    }

    @Override
    public String upload(String fileName, InputStream inputStream, long contentLength, String contentType) {
        String fileKey = UUID.randomUUID() + "-" + fileName;
        Path targetPath = basePath.resolve(fileKey);
        try {
            Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
            log.info("Saved file: {} ({} bytes)", fileKey, contentLength);
            return fileKey;
        } catch (IOException e) {
            throw new RuntimeException("Failed to save file: " + fileName, e);
        }
    }

    @Override
    public InputStream download(String fileKey) {
        try {
            return Files.newInputStream(basePath.resolve(fileKey));
        } catch (IOException e) {
            throw new RuntimeException("File not found: " + fileKey, e);
        }
    }

    @Override
    public void delete(String fileKey) {
        try {
            Files.deleteIfExists(basePath.resolve(fileKey));
            log.info("Deleted file: {}", fileKey);
        } catch (IOException e) {
            log.warn("Failed to delete file: {}", fileKey, e);
        }
    }

    @Override
    public String getFileUrl(String fileKey) {
        return "/api/files/" + fileKey;
    }
}
