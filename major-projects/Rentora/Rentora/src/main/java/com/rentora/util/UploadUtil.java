package com.rentora.util;

import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public final class UploadUtil {

    public static final long MAX_IMAGE_BYTES = 5L * 1024L * 1024L; // 5 MB
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".webp");
    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/png", "image/webp"
    );

    private UploadUtil() {
    }

    /**
     * Resolves upload storage directory outside the public webapp root.
     */
    public static Path getUploadRoot() throws IOException {
        String envDir = System.getenv("RENTORA_UPLOAD_DIR");
        Path root;
        if (envDir != null && !envDir.isBlank()) {
            root = Paths.get(envDir.trim()).toAbsolutePath().normalize();
        } else {
            String catalinaBase = System.getProperty("catalina.base");
            if (catalinaBase != null && !catalinaBase.isBlank()) {
                root = Paths.get(catalinaBase, "rentora-uploads").toAbsolutePath().normalize();
            } else {
                root = Paths.get(System.getProperty("user.home"), "rentora-uploads").toAbsolutePath().normalize();
            }
        }
        Files.createDirectories(root);
        return root;
    }

    /**
     * Validates extension, MIME type, file size, and magic bytes; saves with a random UUID filename
     * inside a subdirectory (e.g. "equipment" or "evidence") and returns relative path like "equipment/<uuid>.jpg".
     */
    public static String saveValidatedImage(Part part, String subFolder) throws IOException {
        if (part == null || part.getSize() <= 0) {
            throw new IllegalArgumentException("Please select an image file to upload.");
        }
        if (part.getSize() > MAX_IMAGE_BYTES) {
            throw new IllegalArgumentException("Image size exceeds the 5 MB limit.");
        }

        String contentType = part.getContentType();
        if (contentType == null || !ALLOWED_MIME_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("Unsupported file type. Only JPG, PNG, and WEBP images are allowed.");
        }

        String submitted = part.getSubmittedFileName();
        String ext = extractSafeExtension(submitted);
        if (ext == null || !ALLOWED_EXTENSIONS.contains(ext)) {
            throw new IllegalArgumentException("Invalid file extension. Only .jpg, .jpeg, .png, and .webp are allowed.");
        }

        byte[] header = new byte[12];
        int read;
        try (InputStream in = part.getInputStream()) {
            read = in.read(header);
        }
        if (!matchesImageMagicBytes(header, read, ext)) {
            throw new IllegalArgumentException("File content does not match a valid JPG, PNG, or WEBP image.");
        }

        String cleanSub = (subFolder == null ? "misc" : subFolder.replaceAll("[^a-zA-Z0-9_-]", ""));
        if (cleanSub.isEmpty()) {
            cleanSub = "misc";
        }
        Path targetDir = getUploadRoot().resolve(cleanSub).normalize();
        Files.createDirectories(targetDir);

        String randomName = UUID.randomUUID() + ext;
        Path destination = targetDir.resolve(randomName).normalize();
        if (!destination.startsWith(targetDir)) {
            throw new SecurityException("Invalid upload destination.");
        }

        try (InputStream in = part.getInputStream()) {
            Files.copy(in, destination, StandardCopyOption.REPLACE_EXISTING);
        }
        return cleanSub + "/" + randomName;
    }

    public static Path resolveExistingImage(String relativePath) throws IOException {
        if (relativePath == null || relativePath.isBlank()) {
            return null;
        }
        String sanitized = relativePath.replace('\\', '/').trim();
        if (sanitized.startsWith("uploads/")) {
            sanitized = sanitized.substring("uploads/".length());
        }
        if (sanitized.contains("..") || sanitized.startsWith("/")) {
            return null;
        }
        Path root = getUploadRoot();
        Path resolved = root.resolve(sanitized).normalize();
        if (!resolved.startsWith(root) || !Files.isRegularFile(resolved)) {
            return null;
        }
        return resolved;
    }

    public static void deleteQuietly(String relativePath) {
        try {
            Path p = resolveExistingImage(relativePath);
            if (p != null) {
                Files.deleteIfExists(p);
            }
        } catch (IOException ignored) {
        }
    }

    private static String extractSafeExtension(String filename) {
        if (filename == null) {
            return null;
        }
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return null;
        }
        return filename.substring(dot).toLowerCase(Locale.ROOT);
    }

    private static boolean matchesImageMagicBytes(byte[] h, int len, String ext) {
        if (len < 4) {
            return false;
        }
        if (".jpg".equals(ext) || ".jpeg".equals(ext)) {
            return (h[0] & 0xFF) == 0xFF && (h[1] & 0xFF) == 0xD8 && (h[2] & 0xFF) == 0xFF;
        }
        if (".png".equals(ext)) {
            return (h[0] & 0xFF) == 0x89 && h[1] == 0x50 && h[2] == 0x4E && h[3] == 0x47;
        }
        if (".webp".equals(ext)) {
            return len >= 12
                    && h[0] == 'R' && h[1] == 'I' && h[2] == 'F' && h[3] == 'F'
                    && h[8] == 'W' && h[9] == 'E' && h[10] == 'B' && h[11] == 'P';
        }
        return false;
    }
}
