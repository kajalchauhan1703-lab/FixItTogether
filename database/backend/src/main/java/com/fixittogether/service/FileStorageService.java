package com.fixittogether.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.fixittogether.exception.ApiException;

// Saves uploaded images into the "uploads" folder and checks they are safe.
// Only the file PATH (like /uploads/abc.png) is stored in MySQL, never the image itself.
@Service
public class FileStorageService {

    private static final long MAX_SIZE = 2L * 1024 * 1024;   // 2 MB
    private static final Pattern SAVED_PATH = Pattern.compile("^/uploads/[A-Za-z0-9-]+\\.(jpg|png|webp)$");

    private final Path uploadDir;

    // "uploads" is created next to the backend folder's pom.xml (the place you run mvn from)
    public FileStorageService(@Value("${app.upload-dir:uploads}") String directory) {
        this.uploadDir = Path.of(directory).toAbsolutePath().normalize();
        try {
            Files.createDirectories(uploadDir);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create the upload folder " + uploadDir, e);
        }
    }

    public Path getUploadDir() {
        return uploadDir;
    }

    // Checks the file, gives it a random name and saves it. Returns the path to store.
    public String save(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw badRequest("Please choose an image");
        }
        if (file.getSize() > MAX_SIZE) {
            throw badRequest("Image is too large (maximum 2 MB)");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not read the image");
        }

        // We look at the real first bytes of the file, because the file name can be faked
        String extension = detectType(bytes);
        if (extension == null) {
            throw badRequest("Only JPG, PNG or WebP images are allowed");
        }

        // A random name stops people overwriting each other's files
        String fileName = UUID.randomUUID() + "." + extension;
        try {
            Files.write(uploadDir.resolve(fileName), bytes);
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not save the image");
        }
        return "/uploads/" + fileName;
    }

    // A path sent by the browser must be one of OUR saved files. Empty means "no image".
    public String cleanPath(String path) {
        if (path == null || path.isBlank()) {
            return null;
        }
        if (!SAVED_PATH.matcher(path).matches()) {
            throw badRequest("Invalid image");
        }
        return path;
    }

    private String detectType(byte[] b) {
        if (b.length > 12) {
            if ((b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
                return "jpg";
            }
            if ((b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') {
                return "png";
            }
            if (b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                    && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') {
                return "webp";
            }
        }
        return null;
    }

    private ApiException badRequest(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, message);
    }
}
