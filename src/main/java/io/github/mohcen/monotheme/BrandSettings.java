package io.github.mohcen.monotheme;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.UnaryOperator;

record BrandSettings(
        String preset,
        Color primary,
        Color accent,
        Color background,
        Integer radius,
        Integer logoHeight,
        Layout layout,
        Boolean gradient,
        Boolean showName,
        String tagline,
        String logoUrl,
        Logo logo,
        String iconUrl,
        Logo icon) {

    private static final String PREFIX = "monotheme.";

    static BrandSettings resolve(UnaryOperator<String> client, UnaryOperator<String> realm, UnaryOperator<String> server,
                                 Consumer<String> invalid) {
        BrandSettings app = read(new Source(key -> client.apply(PREFIX + key), "client " + PREFIX, false, invalid));
        BrandSettings own = read(new Source(key -> realm.apply(PREFIX + key), PREFIX, false, invalid));
        BrandSettings base = read(new Source(key -> server.apply(envName(key)), "", true, invalid));
        return app.over(own.over(base));
    }

    private BrandSettings over(BrandSettings base) {
        boolean ownLogo = logo != null || logoUrl != null;
        boolean ownIcon = icon != null || iconUrl != null;
        return new BrandSettings(
                first(preset, base.preset),
                first(primary, base.primary),
                first(accent, base.accent),
                first(background, base.background),
                first(radius, base.radius),
                first(logoHeight, base.logoHeight),
                first(layout, base.layout),
                first(gradient, base.gradient),
                first(showName, base.showName),
                first(tagline, base.tagline),
                ownLogo ? logoUrl : base.logoUrl,
                ownLogo ? logo : base.logo,
                ownIcon ? iconUrl : base.iconUrl,
                ownIcon ? icon : base.icon);
    }

    static String envName(String key) {
        return "MONOTHEME_" + key.replaceAll("([A-Z])", "_$1").toUpperCase(Locale.ROOT);
    }

    private static BrandSettings read(Source source) {
        return new BrandSettings(
                source.get("preset", BrandSettings::presetName),
                source.get("primaryColor", Color::parse),
                source.get("accentColor", Color::parse),
                source.get("backgroundColor", Color::parse),
                source.get("radius", value -> number(value, 0, 24)),
                source.get("logoHeight", value -> number(value, 16, 120)),
                source.get("layout", Layout::parse),
                source.get("gradient", BrandSettings::onOff),
                source.get("showName", BrandSettings::onOff),
                source.get("tagline", BrandSettings::text),
                source.get("logoUrl", BrandSettings::httpsUrl),
                source.server ? null : readLogo(source, "logo"),
                source.get("iconUrl", BrandSettings::httpsUrl),
                source.server ? null : readLogo(source, "icon"));
    }

    private static Logo readLogo(Source source, String kind) {
        Logo image = source.get(kind + "Image", ImageCleaner::clean);
        return image != null ? image : source.get(kind + "Svg",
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

    private static String presetName(String value) {
        if (!value.matches("[a-z][a-z0-9-]{0,30}")) {
            throw new IllegalArgumentException("not a preset name");
        }
        return value;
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
