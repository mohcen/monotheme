package io.github.mohcen.monotheme;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class BrandCss {

    private static final Color LIGHT_SURFACE = Color.parse("#f3f3ee");
    private static final Color DARK_SURFACE = Color.parse("#232330");
    private static final Pattern LAYOUT = Pattern.compile("--mono-layout:\\s*([a-z]+)");

    private BrandCss() {
    }

    static Layout layout(BrandSettings brand, String preset) {
        if (brand.layout() != null) {
            return brand.layout();
        }
        Matcher matcher = LAYOUT.matcher(preset);
        return matcher.find() ? Layout.parse(matcher.group(1)) : Layout.CARD;
    }

    static String render(BrandSettings brand, String logoPath) {
        StringBuilder all = new StringBuilder();
        StringBuilder light = new StringBuilder();
        StringBuilder dark = new StringBuilder();
        if (brand.primary() != null) {
            Color primary = brand.primary();
            Color text = primary.textOn();
            Color away = text.equals(Color.WHITE) ? new Color(0, 0, 0) : Color.WHITE;
            put(all, "primary", primary.hex());
            put(all, "primary-hover", primary.mix(away, 0.15).hex());
            put(all, "on-primary", text.hex());
            put(light, "link", primary.readableOn(LIGHT_SURFACE).hex());
            put(dark, "link", primary.readableOn(DARK_SURFACE).hex());
            put(all, "panel-text", text.hex());
        }
        if (brand.accent() != null) {
            put(all, "accent", brand.accent().hex());
        } else if (brand.primary() != null) {
            put(all, "accent", brand.primary().rotate(-45).mix(Color.WHITE, 0.4).hex());
        }
        if (brand.background() != null) {
            put(light, "bg", brand.background().hex());
            put(light, "on-bg", brand.background().textOn().hex());
        }
        if (brand.radius() != null) {
            put(all, "radius", brand.radius() + "px");
            put(all, "button-radius", "var(--mono-radius)");
            put(all, "card-radius", "calc(var(--mono-radius) * 1.75)");
        }
        if (brand.logo() != null || brand.logoUrl() != null) {
            put(all, "logo", "url(" + string(brand.logo() != null ? logoPath : brand.logoUrl()) + ")");
            put(all, "logo-width", "100%");
        }
        if (brand.logoHeight() != null) {
            put(all, "logo-height", brand.logoHeight() + "px");
        }
        if (brand.tagline() != null) {
            put(all, "tagline", string(brand.tagline()));
        }
        if (Boolean.FALSE.equals(brand.gradient())) {
            put(all, "page", "var(--mono-bg)");
            put(all, "panel", "var(--mono-primary)");
            put(all, "button", "var(--mono-primary)");
        }
        if (Boolean.FALSE.equals(brand.showName())) {
            put(all, "name-size", "0");
        }
        return block(":root:root:root", all)
                + block(":root:root:root:not(.pf-v5-theme-dark)", light)
                + block(":root:root:root.pf-v5-theme-dark", dark);
    }

    static String file(Layout layout) {
        return "css/layouts/" + layout.name().toLowerCase(Locale.ROOT) + ".css";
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
