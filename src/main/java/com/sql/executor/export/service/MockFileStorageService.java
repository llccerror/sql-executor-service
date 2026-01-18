package com.sql.executor.export.service;

import com.sql.executor.export.exception.FileStorageException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class MockFileStorageService {

    private static final Logger logger = LoggerFactory.getLogger(MockFileStorageService.class);

    private final Path storageLocation;

    public MockFileStorageService(String basePath) {
        this.storageLocation = Paths.get(basePath).toAbsolutePath().normalize();
    }

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(this.storageLocation);
            logger.info("Initialized mock file storage at: {}", storageLocation);
        } catch (IOException e) {
            throw new FileStorageException("Could not create storage directory", e);
        }
    }

    public String storeFile(InputStream inputStream, String fileName, long fileSize) {
        String fileId = UUID.randomUUID().toString();
        Path targetLocation = this.storageLocation.resolve(fileId + ".csv");

        try {
            Files.copy(inputStream, targetLocation, StandardCopyOption.REPLACE_EXISTING);
            logger.info("File stored successfully: fileId={}, fileName={}, size={}", fileId, fileName, fileSize);
            return fileId;
        } catch (IOException e) {
            throw new FileStorageException("Failed to store file: " + fileName, e);
        }
    }

    public Resource loadFileAsResource(String fileId) {
        try {
            Path filePath = this.storageLocation.resolve(fileId + ".csv").normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new FileStorageException("File not found: " + fileId);
            }
        } catch (MalformedURLException e) {
            throw new FileStorageException("File not found: " + fileId, e);
        }
    }

    public void deleteFile(String fileId) {
        try {
            Path filePath = this.storageLocation.resolve(fileId + ".csv").normalize();
            boolean deleted = Files.deleteIfExists(filePath);
            if (deleted) {
                logger.info("File deleted successfully: fileId={}", fileId);
            } else {
                logger.warn("File not found for deletion: fileId={}", fileId);
            }
        } catch (IOException e) {
            throw new FileStorageException("Failed to delete file: " + fileId, e);
        }
    }

    public long getFileSize(String fileId) {
        try {
            Path filePath = this.storageLocation.resolve(fileId + ".csv").normalize();
            return Files.size(filePath);
        } catch (IOException e) {
            throw new FileStorageException("Failed to get file size: " + fileId, e);
        }
    }

    public String storeBytes(byte[] data, String fileName) {
        String fileId = UUID.randomUUID().toString();
        Path targetLocation = this.storageLocation.resolve(fileId + ".csv");

        try (InputStream inputStream = new java.io.ByteArrayInputStream(data);
             FileOutputStream outputStream = new FileOutputStream(targetLocation.toFile())) {
            
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            
            logger.info("File stored successfully: fileId={}, fileName={}, size={}", fileId, fileName, data.length);
            return fileId;
        } catch (IOException e) {
            throw new FileStorageException("Failed to store file: " + fileName, e);
        }
    }
}
