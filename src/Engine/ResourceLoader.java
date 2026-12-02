package Engine;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class ResourceLoader {
    private ResourceLoader() { }

    public static InputStream open(String resourcePath) throws IOException {
        String normalizedPath = normalize(resourcePath);
        InputStream resource = ResourceLoader.class.getClassLoader().getResourceAsStream(normalizedPath);
        if (resource != null) {
            return resource;
        }

        Path filePath = Paths.get(normalizedPath);
        try {
            return Files.newInputStream(filePath);
        } catch (NoSuchFileException e) {
            FileNotFoundException missing = new FileNotFoundException(
                    "Resource not found on the classpath or filesystem: " + normalizedPath);
            missing.initCause(e);
            throw missing;
        }
    }

    private static String normalize(String resourcePath) {
        if (resourcePath == null || resourcePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Resource path must not be empty.");
        }

        String normalizedPath = resourcePath.replace('\\', '/');
        Path path = Paths.get(normalizedPath);
        if (path.isAbsolute()) {
            throw new IllegalArgumentException("Resource path must stay within the resource root: " + resourcePath);
        }
        for (Path segment : path) {
            if (segment.toString().equals("..")) {
                throw new IllegalArgumentException(
                        "Resource path must stay within the resource root: " + resourcePath);
            }
        }
        return normalizedPath;
    }
}
