package com.smarthire.service;

import com.smarthire.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024; // 5 MB
    private final Path uploadDir;

    public FileStorageService(@Value("${app.upload.dir:uploads/resumes}") String dir) {
        this.uploadDir = Paths.get(dir).toAbsolutePath().normalize();
    }

    public String storeResumePdf(MultipartFile file, Long studentId) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please select a PDF resume file to upload.");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new BadRequestException("Resume file size must not exceed 5 MB.");
        }

        String originalName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase();

        boolean isPdfExtension = originalName.endsWith(".pdf");
        boolean isPdfMime = contentType.equals("application/pdf") || contentType.equals("application/x-pdf");
        if (!isPdfExtension || !isPdfMime) {
            throw new BadRequestException("Only PDF files (.pdf) are allowed for resume uploads.");
        }

        try {
            Files.createDirectories(uploadDir);
            String safeFilename = "resume_student_" + studentId + "_" + UUID.randomUUID().toString().substring(0, 8) + ".pdf";
            Path target = uploadDir.resolve(safeFilename).normalize();
            if (!target.startsWith(uploadDir)) {
                throw new BadRequestException("Invalid upload file path.");
            }
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return safeFilename;
        } catch (IOException ex) {
            throw new BadRequestException("Could not store resume file. Please try again.");
        }
    }

    public Resource loadResume(String filename) {
        if (filename == null || filename.isBlank() || filename.contains("..")) {
            throw new BadRequestException("Invalid resume file name.");
        }
        try {
            Path filePath = uploadDir.resolve(filename).normalize();
            if (!filePath.startsWith(uploadDir)) {
                throw new BadRequestException("Invalid resume file path.");
            }
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            }
            throw new BadRequestException("Resume file not found.");
        } catch (MalformedURLException ex) {
            throw new BadRequestException("Resume file could not be loaded.");
        }
    }
}
