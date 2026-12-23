package io.github.mohcen.monotheme;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BrandSettingsTest {

    private final List<String> invalid = new ArrayList<>();

    @Test
    void realmWinsOverServer() {
        BrandSettings brand = resolve(
                Map.of("monotheme.primaryColor", "#111111"),
                Map.of("MONOTHEME_PRIMARY_COLOR", "#222222", "MONOTHEME_RADIUS", "4"));
        assertEquals("#111111", brand.primary().hex());
        assertEquals(4, brand.radius());
        assertNull(brand.layout());
    }

    @Test
    void invalidRealmValueFallsBackToServer() {
        BrandSettings brand = resolve(
                Map.of("monotheme.primaryColor", "red;}"),
                Map.of("MONOTHEME_PRIMARY_COLOR", "#222222"));
        assertEquals("#222222", brand.primary().hex());
        assertEquals(List.of("monotheme.primaryColor"), invalid);
    }

    @ParameterizedTest
    @CsvSource({
            "radius,25", "radius,-1", "radius,1px", "logoHeight,15", "layout,wide", "gradient,maybe",
            "logoUrl,http://example.org/a.svg", "logoUrl,javascript:alert(1)", "logoUrl,https://user@example.org/a",
            "logoUrl,//example.org/a", "logoSvg,<html/>", "logoImage,abc"})
    void reportsInvalidValues(String key, String value) {
        resolve(Map.of("monotheme." + key, value), Map.of());
        assertEquals(List.of("monotheme." + key), invalid);
    }

    @Test
    void realmLogoUrlReplacesServerLogo() {
        BrandSettings brand = resolve(
                Map.of("monotheme.logoSvg", "<svg xmlns=\"http://www.w3.org/2000/svg\"/>"),
                Map.of("MONOTHEME_LOGO_URL", "https://example.org/a.svg"));
        assertNotNull(brand.logo());
        assertNull(brand.logoUrl());
    }

    private BrandSettings resolve(Map<String, String> realm, Map<String, String> server) {
        return BrandSettings.resolve(realm::get, server::get, invalid::add);
    }
}
