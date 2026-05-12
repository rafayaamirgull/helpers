package com.example.image;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;

/**
 * Reads raster image files from disk and returns them as {@link BufferedImage} instances.
 * <p>
 * The reader validates the input path up front so callers get a clear failure when the
 * location is missing, blank, or does not point to a decodable image file.
 */
public class ImageFileReader {

    /**
     * Reads an image from a string path.
     *
     * @param imagePath absolute or relative path to an image file
     * @return decoded image contents
     * @throws IllegalArgumentException when the path is {@code null} or blank
     * @throws IOException when the file does not exist or cannot be decoded as an image
     */
    public BufferedImage read(String imagePath) throws IOException {
        if (imagePath == null) {
            throw new IllegalArgumentException("imagePath must not be null");
        }
        if (imagePath.isBlank()) {
            throw new IllegalArgumentException("imagePath must not be blank");
        }
        return read(Path.of(imagePath));
    }

    /**
     * Reads an image from a {@link Path}.
     *
     * @param imagePath absolute or relative path to an image file
     * @return decoded image contents
     * @throws IllegalArgumentException when the path is {@code null}
     * @throws IOException when the file does not exist or cannot be decoded as an image
     */
    public BufferedImage read(Path imagePath) throws IOException {
        if (imagePath == null) {
            throw new IllegalArgumentException("imagePath must not be null");
        }
        if (!Files.isRegularFile(imagePath)) {
            throw new IOException("Image file not found: " + imagePath);
        }

        // ImageIO returns null for unsupported input instead of throwing, so convert that
        // behavior into an explicit IOException for callers and tests.
        BufferedImage image = ImageIO.read(imagePath.toFile());
        if (image == null) {
            throw new IOException("Unsupported or unreadable image file: " + imagePath);
        }
        return image;
    }
}
