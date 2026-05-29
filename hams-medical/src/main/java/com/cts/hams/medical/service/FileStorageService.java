package com.cts.hams.medical.service;

import com.cts.hams.medical.exception.FileStorageException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final List<String> ALLOWED_TYPES = List.of(
            "application/pdf",
            "image/jpeg",
            "image/jpg",
            "image/png"
    );

    private final Path uploadDir;

    public FileStorageService(@Value("${file.upload-dir}") String uploadDirPath) {
        this.uploadDir = Paths.get(uploadDirPath).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadDir);
        } catch (IOException ex) {
            throw new FileStorageException("Could not create upload directory: " + uploadDirPath, ex);
        }
    }

    public String storeFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new FileStorageException("Cannot store empty file");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new FileStorageException("File type not allowed. Allowed: PDF, JPEG, JPG, PNG");
        }

        String originalFilename = StringUtils.cleanPath(
                file.getOriginalFilename() != null ? file.getOriginalFilename() : "file"
        );

        if (originalFilename.contains("..")) {
            throw new FileStorageException("Filename contains invalid path sequence: " + originalFilename);
        }

        String uniqueFilename = UUID.randomUUID().toString() + "_" + originalFilename;

        try {
            Path targetPath = this.uploadDir.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            return "./uploads/medical-docs/" + uniqueFilename;
        } catch (IOException ex) {
            throw new FileStorageException("Failed to store file: " + originalFilename, ex);
        }
    }

    public Resource loadFileAsResource(String fileUrl) {
        try {
            String filename = Paths.get(fileUrl).getFileName().toString();
            Path filePath   = this.uploadDir.resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            }
            throw new FileStorageException("File not found or not readable: " + filename);
        } catch (MalformedURLException ex) {
            throw new FileStorageException("Malformed file URL: " + fileUrl, ex);
        }
    }

    public void deleteFile(String fileUrl) {
        try {
            String filename = Paths.get(fileUrl).getFileName().toString();
            Path filePath   = this.uploadDir.resolve(filename).normalize();
            Files.deleteIfExists(filePath);
        } catch (IOException ex) {
            throw new FileStorageException("Failed to delete file: " + fileUrl, ex);
        }
    }
}