package com.ats.service;

import com.ats.exception.BadRequestException;
import com.ats.exception.FileStorageException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.util.Arrays;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Logger log = LoggerFactory.getLogger(FileStorageService.class);
    private static final byte[] PDF_MAGIC_BYTES = new byte[]{'%', 'P', 'D', 'F', '-'};
    private static final long MAX_SIZE_BYTES = 5L * 1024 * 1024; // 5 MB

    private final Path uploadRoot;

    public FileStorageService(@Value("${app.storage.upload-dir:./uploads/resumes}") String uploadDir) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadRoot);
        } catch (IOException ex) {
            throw new FileStorageException("Could not initialize resume upload directory", ex);
        }
    }

    public String storePdf(MultipartFile file) {
        validatePdf(file);

        String originalName = StringUtils.cleanPath(
                file.getOriginalFilename() == null ? "resume.pdf" : file.getOriginalFilename()
        );
        if (originalName.contains("..")) {
            throw new BadRequestException("Invalid filename");
        }

        String storedFileName = UUID.randomUUID() + ".pdf";
        Path target = this.uploadRoot.resolve(storedFileName).normalize();
        if (!target.startsWith(this.uploadRoot)) {
            throw new BadRequestException("Invalid storage path");
        }

        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, target, StandardCopyOption.REPLACE_EXISTING);
            return target.toString();
        } catch (IOException ex) {
            throw new FileStorageException("Failed to store resume PDF", ex);
        }
    }

    public Resource loadAsResource(String storedPath) {
        try {
            Path path = Paths.get(storedPath).toAbsolutePath().normalize();
            if (!path.startsWith(this.uploadRoot)) {
                throw new FileStorageException("Unauthorized file access attempt");
            }
            Resource resource = new UrlResource(path.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new FileStorageException("Resume file not found on storage");
            }
            return resource;
        } catch (MalformedURLException ex) {
            throw new FileStorageException("Invalid resume file path", ex);
        }
    }

    public void deleteQuietly(String storedPath) {
        try {
            Path path = Paths.get(storedPath).toAbsolutePath().normalize();
            if (path.startsWith(this.uploadRoot)) {
                Files.deleteIfExists(path);
            }
        } catch (IOException ex) {
            log.warn("Could not delete resume file {}: {}", storedPath, ex.getMessage());
        }
    }

    public String extractPdfText(String storedPath) {
        try (PDDocument document = Loader.loadPDF(Paths.get(storedPath).toFile())) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            return text == null ? "" : text.trim();
        } catch (Exception ex) {
            log.warn("Could not extract text from PDF {}: {}", storedPath, ex.getMessage());
            return "";
        }
    }

    private void validatePdf(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please select a PDF file to upload");
        }
        if (file.getSize() > MAX_SIZE_BYTES) {
            throw new BadRequestException("Resume file must be 5 MB or smaller");
        }
        String fileName = file.getOriginalFilename();
        if (fileName == null || !fileName.toLowerCase().endsWith(".pdf")) {
            throw new BadRequestException("Only .pdf resume files are allowed");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.equalsIgnoreCase("application/pdf")) {
            throw new BadRequestException("Invalid content type. Only application/pdf is allowed");
        }
        try (InputStream is = file.getInputStream()) {
            byte[] header = new byte[PDF_MAGIC_BYTES.length];
            int read = is.read(header);
            if (read < PDF_MAGIC_BYTES.length || !Arrays.equals(header, PDF_MAGIC_BYTES)) {
                throw new BadRequestException("Uploaded file is not a valid PDF document");
            }
        } catch (IOException ex) {
            throw new BadRequestException("Could not read uploaded file");
        }
    }
}
