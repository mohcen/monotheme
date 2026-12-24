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
    void layoutsChangeOnlyVariables() {
        assertEquals("", css(Map.of("monotheme.layout", "split")));
        assertTrue(css(Map.of("monotheme.layout", "card")).contains("--mono-card-shadow"));
        assertTrue(css(Map.of("monotheme.layout", "minimal")).contains("--mono-page: var(--mono-surface)"));
    }

    private static String css(Map<String, String> realm) {
        return BrandCss.render(BrandSettings.resolve(key -> null, realm::get, key -> null, key -> { }), "logo?v=1");
    }
}
