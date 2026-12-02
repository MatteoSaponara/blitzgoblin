package Level;

import Engine.Config;
import Engine.ResourceLoader;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class MapFileStorage {
    private MapFileStorage() { }

    public static InputStream open(String fileName) throws IOException {
        validateFileName(fileName);

        Path workingDirectoryMap = Paths.get(Config.MAP_FILES_PATH).resolve(fileName);
        InputStream map = openIfPresent(workingDirectoryMap);
        if (map != null) {
            return map;
        }

        Path userMap = getUserMapDirectory().resolve(fileName);
        map = openIfPresent(userMap);
        if (map != null) {
            return map;
        }

        return ResourceLoader.open(Config.MAP_FILES_PATH + fileName);
    }

    public static Path getWritablePath(String fileName) throws IOException {
        validateFileName(fileName);

        Path workingDirectory = Paths.get(Config.MAP_FILES_PATH);
        if (Files.isDirectory(workingDirectory) && Files.isWritable(workingDirectory)) {
            return workingDirectory.resolve(fileName);
        }

        Path userDirectory = getUserMapDirectory();
        Files.createDirectories(userDirectory);
        return userDirectory.resolve(fileName);
    }

    private static Path getUserMapDirectory() {
        return Paths.get(System.getProperty("user.home"), ".blitzgoblin", "MapFiles");
    }

    private static InputStream openIfPresent(Path path) throws IOException {
        try {
            return Files.newInputStream(path);
        } catch (NoSuchFileException e) {
            return null;
        }
    }

    private static void validateFileName(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException("Map file name must not be empty.");
        }
        Path path = Paths.get(fileName);
        if (path.isAbsolute() || path.getNameCount() != 1 || fileName.contains("/") || fileName.contains("\\")
                || fileName.equals(".") || fileName.equals("..")) {
            throw new IllegalArgumentException("Map file name must be a single file name: " + fileName);
        }
    }
}
