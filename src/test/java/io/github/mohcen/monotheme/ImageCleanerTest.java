package io.github.mohcen.monotheme;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

class ImageCleanerTest {

    @Test
    void readsPngAndJpeg() throws IOException {
        assertEquals("image/png", ImageCleaner.clean(encode(image("png", 8, 8))).contentType());
        assertEquals("image/jpeg", ImageCleaner.clean(encode(image("jpeg", 8, 8))).contentType());
    }

    @Test
    void acceptsDataUrls() throws IOException {
        assertEquals("image/png", ImageCleaner.clean("data:image/png;base64," + encode(image("png", 8, 8))).contentType());
    }

    @Test
    void dropsAppendedData() throws IOException {
        ByteArrayOutputStream data = new ByteArrayOutputStream();
        data.write(image("png", 8, 8));
        data.write("<script>evil()</script>".getBytes(StandardCharsets.UTF_8));
        byte[] clean = ImageCleaner.clean(encode(data.toByteArray())).data();
        assertFalse(new String(clean, StandardCharsets.ISO_8859_1).contains("evil"));
    }

    @Test
    void rejectsOtherFormats() throws IOException {
        String gif = encode(image("gif", 8, 8));
        String text = encode("hello".getBytes(StandardCharsets.UTF_8));
        assertThrows(IllegalArgumentException.class, () -> ImageCleaner.clean(gif));
        assertThrows(IllegalArgumentException.class, () -> ImageCleaner.clean(text));
        assertThrows(IllegalArgumentException.class, () -> ImageCleaner.clean("%%%"));
    }

    @Test
    void rejectsLargeImages() throws IOException {
        String wide = encode(image("png", 1025, 1));
        assertThrows(IllegalArgumentException.class, () -> ImageCleaner.clean(wide));
        assertThrows(IllegalArgumentException.class, () -> ImageCleaner.clean("A".repeat(200_000)));
    }

    private static byte[] image(String format, int width, int height) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB), format, out);
        return out.toByteArray();
    }

    private static String encode(byte[] data) {
        return Base64.getEncoder().encodeToString(data);
    }
}
