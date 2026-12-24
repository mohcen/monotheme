package io.github.mohcen.monotheme;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ColorTest {

    @Test
    void expandsShortHex() {
        assertEquals("#1122ff", Color.parse("#12f").hex());
    }

    @ParameterizedTest
    @ValueSource(strings = {"red", "#12", "#12345", "#1234567", "#ggg", "#fff;}", "rgb(0,0,0)", "#fff\n"})
    void rejectsEverythingElse(String value) {
        assertThrows(IllegalArgumentException.class, () -> Color.parse(value));
    }

    @Test
    void contrastOfBlackAndWhite() {
        assertEquals(21.0, new Color(0, 0, 0).contrast(Color.WHITE), 0.01);
    }

    @ParameterizedTest
    @ValueSource(strings = {"#3730a3", "#facc15", "#ffffff", "#000000", "#0f766e", "#f97316", "#888888"})
    void textAndLinksStayReadable(String value) {
        Color color = Color.parse(value);
        Color dark = Color.parse("#1c1917");
        assertTrue(color.contrast(color.textOn()) >= 4.0);
        assertTrue(color.readableOn(Color.WHITE).contrast(Color.WHITE) >= 4.5);
        assertTrue(color.readableOn(dark).contrast(dark) >= 4.5);
    }

    @Test
    void rotatesTheHue() {
        assertEquals("#ffff00", Color.parse("#ff0000").rotate(60).hex());
        assertEquals("#00ff00", Color.parse("#ff0000").rotate(120).hex());
        assertEquals("#ff00ff", Color.parse("#ff0000").rotate(-60).hex());
        assertEquals("#777777", Color.parse("#777777").rotate(90).hex());
    }

    @Test
    void keepsAReadableColour() {
        Color color = Color.parse("#3730a3");
        assertEquals(color, color.readableOn(Color.WHITE));
    }
}
