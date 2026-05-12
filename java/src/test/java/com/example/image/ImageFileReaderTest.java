package com.example.image;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import javax.swing.AbstractAction;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * Tests the expected success and failure behavior of {@link ImageFileReader}.
 * <p>
 * The suite uses the checked-in sample image for deterministic assertions and includes
 * a manual preview test for local visual verification.
 */
class ImageFileReaderTest {

    private final ImageFileReader reader = new ImageFileReader();

    @Test
    void read_path_returnsImageFromFile() throws IOException {
        // Use the real sample asset so the test covers file-system access and image decoding.
        Path imagePath = Path.of("src", "test", "data", "sample.png").toAbsolutePath();

        var image = reader.read(imagePath);

        // These dimensions are fixed for the sample image and confirm that decoding succeeded.
        assertNotNull(image);
        assertEquals(1189, image.getWidth());
        assertEquals(665, image.getHeight());
    }

    @Test
    void read_stringPath_returnsImageFromFile() throws IOException {
        // Exercise the string-based overload separately from the Path-based overload.
        String imagePath = Path.of("src", "test", "data", "sample.png").toAbsolutePath().toString();

        var image = reader.read(imagePath);

        // The overload should produce the same decoded image characteristics.
        assertNotNull(image);
        assertEquals(1189, image.getWidth());
        assertEquals(665, image.getHeight());
    }

    @Test
    void read_nullPath_throws() {
        // A null Path is a caller error and should fail before any file-system access.
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> reader.read((Path) null));
        assertEquals("imagePath must not be null", error.getMessage());
    }

    @Test
    void read_blankStringPath_throws() {
        // Blank input should be rejected so callers do not get ambiguous path parsing errors.
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> reader.read("  "));
        assertEquals("imagePath must not be blank", error.getMessage());
    }

    @Test
    void read_missingFile_throws() {
        // This path is intentionally absent to verify the missing-file branch.
        Path missingPath = Path.of("src", "test", "data", "missing.png").toAbsolutePath();

        IOException error = assertThrows(IOException.class, () -> reader.read(missingPath));
        assertTrue(error.getMessage().contains("Image file not found"));
    }

    @Test
    void read_unsupportedFile_throws() throws IOException {
        // Create a real file with non-image content so the reader reaches ImageIO decoding.
        Path tempFile = Files.createTempFile("image-reader-test", ".txt");
        Files.writeString(tempFile, "not an image");

        try {
            IOException error = assertThrows(IOException.class, () -> reader.read(tempFile));
            assertTrue(error.getMessage().contains("Unsupported or unreadable image file"));
        } finally {
            // Always remove the temporary file so repeated local runs stay clean.
            Files.deleteIfExists(tempFile);
        }
    }

    // @Disabled("Manual UI test. Enable locally to preview the image and press q to close the window.")
    @Test
    void displayReadImageAndCloseWindowOnQ() throws Exception {
        // Swing-based preview requires a desktop environment and an available display server.
        if (GraphicsEnvironment.isHeadless()) {
            throw new IllegalStateException("This manual UI test requires a non-headless environment");
        }

        Path imagePath = Path.of("src", "test", "data", "sample.png").toAbsolutePath();
        var image = reader.read(imagePath);
        CountDownLatch windowClosed = new CountDownLatch(1);

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Image Preview - press q to close");
            frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    // Release the test thread once the window is closed by keyboard or mouse.
                    windowClosed.countDown();
                }
            });

            // Wrap the image in a scroll pane so large images remain viewable without resizing.
            JLabel imageLabel = new JLabel(new ImageIcon(image));
            JScrollPane scrollPane = new JScrollPane(imageLabel);
            scrollPane.setPreferredSize(new Dimension(960, 720));

            // Map both lowercase and uppercase Q to the same close action.
            Runnable closeWindow = frame::dispose;
            frame.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .put(KeyStroke.getKeyStroke(KeyEvent.VK_Q, 0), "closeWindow");
            frame.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .put(KeyStroke.getKeyStroke(KeyEvent.VK_Q, KeyEvent.SHIFT_DOWN_MASK), "closeWindow");
            frame.getRootPane().getActionMap().put("closeWindow", new AbstractAction() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    closeWindow.run();
                }
            });

            frame.setContentPane(scrollPane);
            frame.pack();
            frame.setLocationByPlatform(true);
            frame.setVisible(true);
        });

        // Keep the test alive long enough for a manual close while still failing eventually.
        assertTrue(windowClosed.await(5, TimeUnit.MINUTES), "Press q or close the window to finish the manual test");
    }
}
