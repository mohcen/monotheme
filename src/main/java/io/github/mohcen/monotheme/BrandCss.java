package io.github.mohcen.monotheme;

final class BrandCss {

    private static final Color DARK_SURFACE = Color.parse("#1c1917");

    private BrandCss() {
    }

    static String render(BrandSettings brand, String logoPath) {
        StringBuilder light = new StringBuilder();
        StringBuilder dark = new StringBuilder();
        if (brand.primary() != null) {
            Color primary = brand.primary();
            Color text = primary.textOn();
            Color away = text.equals(Color.WHITE) ? new Color(0, 0, 0) : Color.WHITE;
            put(light, "primary", primary.hex());
            put(light, "primary-hover", primary.mix(away, 0.15).hex());
            put(light, "on-primary", text.hex());
            put(light, "link", primary.readableOn(Color.WHITE).hex());
            put(dark, "link", primary.readableOn(DARK_SURFACE).hex());
        }
        if (brand.accent() != null) {
            put(light, "accent", brand.accent().hex());
        }
        if (brand.background() != null) {
            put(light, "bg", brand.background().hex());
            put(light, "on-bg", brand.background().textOn().hex());
            put(dark, "bg", "#0c0a09");
            put(dark, "on-bg", "#f5f5f4");
        }
        if (brand.radius() != null) {
            put(light, "radius", brand.radius() + "px");
        }
        if (brand.logoHeight() != null) {
            put(light, "logo-height", brand.logoHeight() + "px");
        }
        if (brand.logo() != null) {
            put(light, "logo", "url(" + string(logoPath) + ")");
        } else if (brand.logoUrl() != null) {
            put(light, "logo", "url(" + string(brand.logoUrl()) + ")");
        }
        if (brand.tagline() != null) {
            put(light, "tagline", string(brand.tagline()));
        }
        if (Boolean.FALSE.equals(brand.gradient())) {
            put(light, "panel", "var(--mono-primary)");
        }
        if (brand.layout() != null && brand.layout() != Layout.SPLIT) {
            centred(light, brand.layout());
        }
        return block(":root:root", light) + block(":root.pf-v5-theme-dark", dark);
    }

    private static void centred(StringBuilder css, Layout layout) {
        put(css, "columns", "minmax(0, 1fr)");
        put(css, "rows", "auto auto");
        put(css, "areas", "\"header\" \"main\"");
        put(css, "align", "center");
        put(css, "panel", "none");
        put(css, "panel-text", "var(--mono-on-bg)");
        put(css, "panel-align", "center");
        put(css, "logo-position", "center");
        put(css, "page", "var(--mono-bg)");
        if (layout == Layout.CARD) {
            put(css, "card", "var(--mono-surface)");
            put(css, "card-shadow", "0 12px 40px rgb(0 0 0 / 12%)");
        } else {
            put(css, "page", "var(--mono-surface)");
            put(css, "panel-text", "var(--mono-text)");
        }
    }

    static String string(String value) {
        StringBuilder out = new StringBuilder("\"");
        value.codePoints().forEach(c -> {
            if (Character.isLetterOrDigit(c) || c == ' ') {
                out.appendCodePoint(c);
            } else {
                out.append('\\').append(Integer.toHexString(c)).append(' ');
            }
        });
        return out.append('"').toString();
    }

    private static void put(StringBuilder css, String name, String value) {
        css.append("  --mono-").append(name).append(": ").append(value).append(";\n");
    }

    private static String block(String selector, StringBuilder body) {
        return body.isEmpty() ? "" : selector + " {\n" + body + "}\n";
    }
}
