package io.github.mohcen.monotheme;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.UnaryOperator;

record BrandSettings(
        Color primary,
        Color accent,
        Color background,
        Integer radius,
        Integer logoHeight,
        Layout layout,
        Boolean gradient,
        String tagline,
        String logoUrl,
        Logo logo) {

    static BrandSettings resolve(UnaryOperator<String> realm, UnaryOperator<String> server, Consumer<String> invalid) {
        Source realmSource = new Source(key -> realm.apply("monotheme." + key), "monotheme.", false, invalid);
        Source serverSource = new Source(key -> server.apply(envName(key)), "", true, invalid);
        BrandSettings own = read(realmSource);
        BrandSettings base = read(serverSource);
        boolean ownLogo = own.logo != null || own.logoUrl != null;
        return new BrandSettings(
                first(own.primary, base.primary),
                first(own.accent, base.accent),
                first(own.background, base.background),
                first(own.radius, base.radius),
                first(own.logoHeight, base.logoHeight),
                first(own.layout, base.layout),
                first(own.gradient, base.gradient),
                first(own.tagline, base.tagline),
                ownLogo ? own.logoUrl : base.logoUrl,
                own.logo);
    }

    static String envName(String key) {
        return "MONOTHEME_" + key.replaceAll("([A-Z])", "_$1").toUpperCase(Locale.ROOT);
    }

    private static BrandSettings read(Source source) {
        return new BrandSettings(
                source.get("primaryColor", Color::parse),
                source.get("accentColor", Color::parse),
                source.get("backgroundColor", Color::parse),
                source.get("radius", value -> number(value, 0, 24)),
                source.get("logoHeight", value -> number(value, 16, 120)),
                source.get("layout", Layout::parse),
                source.get("gradient", BrandSettings::onOff),
                source.get("tagline", BrandSettings::text),
                source.get("logoUrl", BrandSettings::httpsUrl),
                source.server ? null : readLogo(source));
    }

    private static Logo readLogo(Source source) {
        Logo image = source.get("logoImage", ImageCleaner::clean);
        return image != null ? image : source.get("logoSvg",
                value -> new Logo("image/svg+xml", SvgSanitizer.clean(value).getBytes(StandardCharsets.UTF_8)));
    }

    private static Integer number(String value, int min, int max) {
        int number = Integer.parseInt(value);
        if (number < min || number > max) {
            throw new IllegalArgumentException("out of range");
        }
        return number;
    }

    private static Boolean onOff(String value) {
        return switch (value.toLowerCase(Locale.ROOT)) {
            case "on" -> true;
            case "off" -> false;
            default -> throw new IllegalArgumentException("expected on or off");
        };
    }

    private static String text(String value) {
        if (value.length() > 120) {
            throw new IllegalArgumentException("too long");
        }
        return value;
    }

    private static String httpsUrl(String value) {
        URI uri = URI.create(value);
        if (value.length() > 500 || !"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null
                || uri.getUserInfo() != null) {
            throw new IllegalArgumentException("expected an https url");
        }
        return uri.toASCIIString();
    }

    private static <T> T first(T own, T base) {
        return own != null ? own : base;
    }

    private record Source(UnaryOperator<String> values, String prefix, boolean server, Consumer<String> invalid) {

        <T> T get(String key, Function<String, T> parser) {
            String value = values.apply(key);
            if (value == null || value.isBlank()) {
                return null;
            }
            try {
                return parser.apply(value.strip());
            } catch (IllegalArgumentException e) {
                invalid.accept(server ? envName(key) : prefix + key);
                return null;
            }
        }
    }
}
