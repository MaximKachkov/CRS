package com.mycompany.crsproject.util;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public final class FileStorageUtil {

    private static final String DATA_DIR_NAME = "data";

    private FileStorageUtil() {}

    private static void ensureDataDirectoryExists() throws IOException {
        Path dataDir = Paths.get(DATA_DIR_NAME);
        if (!Files.exists(dataDir)) {
            Files.createDirectories(dataDir); // create ./data folder if missing
        }
    }

    private static Path resolvePath(String fileName) throws IOException {
        ensureDataDirectoryExists(); // make sure data directory exists before resolving file
        return Paths.get(DATA_DIR_NAME, fileName);
    }

    public static Path getDataDirectory() {
        try {
            ensureDataDirectoryExists(); // guarantee directory exists for callers
            return Paths.get(DATA_DIR_NAME);
        } catch (IOException e) {
            throw new RuntimeException("Failed to ensure data directory exists", e);
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> List<T> readList(String fileName) {
        try {
            Path path = resolvePath(fileName);
            if (!Files.exists(path)) {
                return new ArrayList<>(); // treat missing file as empty storage
            }

            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(path.toFile()))) {
                Object obj = ois.readObject();
                if (obj instanceof List<?>) {
                    return (List<T>) obj; // expected format: serialized List<T>
                }
            }

        } catch (InvalidClassException ice) {
            // happens when serialized data doesn't match current class versions
            try {
                Path badPath = quarantineBadFile(fileName);
                System.out.println("WARNING: Incompatible data file '" + fileName
                        + "'. Moved to: " + badPath.getFileName()
                        + " (Reason: " + ice.getMessage() + ")");
            } catch (Exception e) {
                System.out.println("WARNING: Incompatible data file '" + fileName
                        + "' and failed to quarantine. Reason=" + e.getMessage());
            }
            return new ArrayList<>();

        } catch (IOException | ClassNotFoundException e) {
            System.out.println("WARNING: Failed to read file '" + fileName + "': " + e.getMessage());
            return new ArrayList<>();
        }

        return new ArrayList<>(); // fallback if file exists but isn't a List
    }

    public static <T> void writeList(String fileName, List<T> data) {
        if (data == null) {
            throw new IllegalArgumentException("Data list cannot be null"); // avoid writing null into storage
        }
        try {
            Path path = resolvePath(fileName);
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(path.toFile()))) {
                oos.writeObject(data); // serialize list to disk
            }
        } catch (IOException e) {
            System.out.println("WARNING: Failed to write file '" + fileName + "': " + e.getMessage());
        }
    }

    private static Path quarantineBadFile(String fileName) throws IOException {
        Path original = resolvePath(fileName);

        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")); // timestamp for uniqueness
        String safeName = fileName.replaceAll("[^a-zA-Z0-9._-]", "_"); // sanitize filename for filesystem

        Path bad = Paths.get(DATA_DIR_NAME, safeName + ".bad_" + ts);
        Files.move(original, bad, StandardCopyOption.REPLACE_EXISTING); // move aside the incompatible file
        return bad;
    }
}
