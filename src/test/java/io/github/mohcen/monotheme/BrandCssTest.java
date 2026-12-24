package io.github.mohcen.monotheme;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class BrandCssTest {

    @Test
    void emptyWithoutBranding() {
        assertEquals("", css(Map.of()));
    }

    @Test
    void lightPrimaryGetsDarkText() {
        assertTrue(css(Map.of("monotheme.primaryColor", "#facc15")).contains("--mono-on-primary: #1c1917;"));
    }

    @Test
    void taglineCannotLeaveItsString() {
        String css = css(Map.of("monotheme.tagline", "a\"; } body { display: none } </style>\n\\"));
        assertFalse(css.contains("body {"));
        assertFalse(css.contains("</style"));
        assertEquals(1, css.chars().filter(c -> c == '}').count());
    }

    @Test
    void logoUrlCannotLeaveItsString() {
        String css = css(Map.of("monotheme.logoUrl", "https://example.org/a.svg?x=')*{}"));
        assertFalse(css.contains("*{"));
    }

    @Test
    void presetPicksTheLayoutUnlessSet() {
        BrandSettings plain = BrandSettings.resolve(key -> null, key -> null, key -> null, key -> { });
        BrandSettings split = BrandSettings.resolve(key -> null, Map.of("monotheme.layout", "split")::get, key -> null, key -> { });
        assertEquals(Layout.MINIMAL, BrandCss.layout(plain, ":root { --mono-layout: minimal; }"));
        assertEquals(Layout.CARD, BrandCss.layout(plain, ""));
        assertEquals(Layout.SPLIT, BrandCss.layout(split, ":root { --mono-layout: minimal; }"));
    }

    private static String css(Map<String, String> realm) {
        return BrandCss.render(BrandSettings.resolve(key -> null, realm::get, key -> null, key -> { }), "logo?v=1");
    }
}
