package io.github.mohcen.monotheme;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.jupiter.api.Test;

class BrandTest {

    private static final String PRESET = ":root:root { --mono-primary: #0f766e; }";

    private static Brand brand(String name, Map<String, String> realm) {
        return new Brand(BrandSettings.resolve(key -> null, realm::get, key -> null, key -> { }), PRESET, name);
    }

    @Test
    void primaryComesFromThePresetUnlessSet() {
        assertEquals("#0f766e", brand("Shop", Map.of()).primary().hex());
        assertEquals("#ffd400", brand("Shop", Map.of("monotheme.primaryColor", "#ffd400")).primary().hex());
    }

    @Test
    void iconShowsTheFirstLetter() {
        assertTrue(icon("shop").contains(">S</text>"));
        assertTrue(icon("<b>").contains(">B</text>"));
        assertTrue(icon("<&>").contains(">M</text>"));
        assertTrue(icon("فروشگاه").contains(">ف</text>"));
        assertTrue(icon("shop").contains("fill=\"#0f766e\""));
    }

    private static String icon(String name) {
        return new String(brand(name, Map.of()).generatedIcon().data(), StandardCharsets.UTF_8);
    }
}
