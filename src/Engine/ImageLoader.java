package Engine;

import Utils.ImageUtils;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

// contains a bunch of helpful methods for loading images file into the game
public class ImageLoader {
    private static final String RESOURCES_PREFIX = "Resources/";
    private static final Map<String, Map<Integer, BufferedImage>> imageCache = new HashMap<>();

    // loads an image and sets its transparent color to the one defined in the Config class
    public static BufferedImage load(String imageFileName) {
        return ImageLoader.load(imageFileName, Config.TRANSPARENT_COLOR);
    }

    // loads an image and allows the transparent color to be specified
    public static synchronized BufferedImage load(String imageFileName, Color transparentColor) {
        int transparentColorRGB = transparentColor.getRGB() | 0xFF000000;
        Map<Integer, BufferedImage> imagesByColor = imageCache.get(imageFileName);
        if (imagesByColor != null && imagesByColor.containsKey(transparentColorRGB)) {
            return imagesByColor.get(transparentColorRGB);
        }

        Set<String> candidatePaths = buildCandidatePaths(imageFileName);

        try (InputStream stream = openFirstAvailableStream(candidatePaths)) {
            if (stream == null) {
                throw new IllegalStateException(
                        "Unable to find image resource on classpath: tried " + candidatePaths);
            }
            BufferedImage initialImage = ImageIO.read(stream);
            if (initialImage == null) {
                throw new IllegalStateException(
                        "Unsupported or unreadable image format for: " + imageFileName + " (tried " + candidatePaths + ")");
            }
            BufferedImage image = ImageUtils.transformColorToTransparency(initialImage, transparentColor);
            if (imagesByColor == null) {
                imagesByColor = new HashMap<>();
                imageCache.put(imageFileName, imagesByColor);
            }
            imagesByColor.put(transparentColorRGB, image);
            return image;
        } catch (IOException e) {
            System.out.println("Unable to find file " + candidatePaths);
            throw new RuntimeException(e);
        }
    }

    private static Set<String> buildCandidatePaths(String imageFileName) {
        Set<String> candidates = new LinkedHashSet<>();

        String combined = normalizeResourcePath(Config.RESOURCES_PATH + imageFileName);
        if (!combined.isEmpty()) {
            candidates.add(combined);
        }

        String rawNormalized = normalizeResourcePath(imageFileName);
        if (!rawNormalized.isEmpty()) {
            candidates.add(rawNormalized);
        }

        String strippedResources = stripLeadingResourcesPrefix(rawNormalized);
        if (!strippedResources.isEmpty()) {
            candidates.add(strippedResources);
        }

        String strippedCombined = stripLeadingResourcesPrefix(combined);
        if (!strippedCombined.isEmpty()) {
            candidates.add(strippedCombined);
        }

        return candidates;
    }

    private static String normalizeResourcePath(String path) {
        if (path == null) {
            return "";
        }
        String normalized = path.replace('\\', '/');
        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        return normalized;
    }

    private static String stripLeadingResourcesPrefix(String normalizedPath) {
        String current = normalizedPath;
        while (current.startsWith(RESOURCES_PREFIX)) {
            current = current.substring(RESOURCES_PREFIX.length());
        }
        return current;
    }

    private static InputStream openFirstAvailableStream(Set<String> candidatePaths) {
        ClassLoader classLoader = ImageLoader.class.getClassLoader();
        for (String path : candidatePaths) {
            InputStream stream = classLoader.getResourceAsStream(path);
            if (stream != null) {
                return stream;
            }
        }
        return null;
    }

    // loads a piece of an image from an image file and sets its transparent color to the one defined in the Config class
    public static BufferedImage loadSubImage(String imageFileName, int x, int y, int width, int height) {
        return ImageLoader.loadSubImage(imageFileName, Config.TRANSPARENT_COLOR, x, y, width, height);
    }

    // loads a piece of an image from an image file and allows the transparent color to be specified
    public static BufferedImage loadSubImage(String imageFileName, Color transparentColor, int x, int y, int width, int height) {
        return ImageLoader.load(imageFileName, transparentColor).getSubimage(x, y, width, height);
    }
}