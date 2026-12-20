package com.nextgen.voting.service;

import com.nextgen.voting.exception.ApiException;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/** Saves candidate photos to the uploads folder with random file names. */
@Service
public class FileStorageService {

    private static final Map<String, String> ALLOWED_TYPES = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp");

    private final Path root;

    public FileStorageService(@Value("${app.upload-dir}") String uploadDir) {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot create upload folder " + root, e);
        }
    }

    public Path getRoot() { return root; }

    /** Returns the stored file name, or null when no file was sent. */
    public String storeImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        String extension = ALLOWED_TYPES.get(file.getContentType());
        if (extension == null) {
            throw ApiException.badRequest("Photo must be a JPG, PNG or WEBP image.");
        }
        String fileName = UUID.randomUUID() + extension;
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, root.resolve(fileName));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save photo", e);
        }
        return fileName;
    }

    public void delete(String fileName) {
        if (fileName == null) {
            return;
        }
        Path target = root.resolve(fileName).normalize();
        if (!target.startsWith(root)) {
            return;   // never delete outside the uploads folder
        }
        try {
            Files.deleteIfExists(target);
        } catch (IOException ignored) {
            // a missing photo is not worth failing the request for
        }
    }
}
