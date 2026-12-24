package io.github.mohcen.monotheme;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jboss.logging.Logger;
import org.keycloak.models.ClientModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.theme.Theme;

record Brand(BrandSettings settings, String preset, String name) {

    private static final Logger LOG = Logger.getLogger(Brand.class);
    private static final String DEFAULT_PRESET = "aurora";
    private static final Pattern PRIMARY = Pattern.compile("--mono-primary:\\s*(#[0-9a-fA-F]{6})");
    private static final Set<String> REPORTED = ConcurrentHashMap.newKeySet();

    static Brand of(KeycloakSession session, RealmModel realm, ClientModel client) {
        BrandSettings settings = BrandSettings.resolve(client == null ? key -> null : client::getAttribute,
                realm::getAttribute, System::getenv, key -> report(realm, key));
        String preset = settings.preset() == null ? null : file(session, "css/presets/" + settings.preset() + ".css");
        if (preset == null) {
            if (settings.preset() != null) {
                report(realm, "preset " + settings.preset());
            }
            preset = file(session, "css/presets/" + DEFAULT_PRESET + ".css");
        }
        String title = realm.getDisplayName();
        return new Brand(settings, preset, title == null || title.isBlank() ? realm.getName() : title);
    }

    Color primary() {
        if (settings.primary() != null) {
            return settings.primary();
        }
        Matcher matcher = PRIMARY.matcher(preset);
        return matcher.find() ? Color.parse(matcher.group(1)) : Color.parse("#5b3df5");
    }

    Logo generatedIcon() {
        int first = name.codePoints().filter(Character::isLetterOrDigit).findFirst().orElse('M');
        String letter = new String(Character.toChars(Character.toUpperCase(first)));
        Color primary = primary();
        String svg = "<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 64 64\">"
                + "<rect width=\"64\" height=\"64\" rx=\"16\" fill=\"" + primary.hex() + "\"/>"
                + "<text x=\"32\" y=\"34\" fill=\"" + primary.textOn().hex() + "\" font-family=\"system-ui,sans-serif\""
                + " font-size=\"38\" font-weight=\"700\" text-anchor=\"middle\" dominant-baseline=\"central\">" + letter + "</text></svg>";
        return new Logo("image/svg+xml", svg.getBytes(StandardCharsets.UTF_8));
    }

    String logoQuery(String client) {
        return "?v=" + hash(settings.logo().data())
                + (client == null ? "" : "&client=" + URLEncoder.encode(client, StandardCharsets.UTF_8));
    }

    static String file(KeycloakSession session, String path) {
        try {
            for (Theme theme : List.of(session.theme().getTheme(Theme.Type.LOGIN), session.theme().getTheme("monotheme", Theme.Type.LOGIN))) {
                try (InputStream in = theme.getResourceAsStream(path)) {
                    if (in != null) {
                        return new String(in.readAllBytes(), StandardCharsets.UTF_8);
                    }
                }
            }
            return null;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static String hash(byte[] data) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(data);
            return HexFormat.of().formatHex(digest, 0, 8);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void report(RealmModel realm, String name) {
        if (REPORTED.add(realm.getId() + "/" + name)) {
            LOG.warnf("monotheme: ignoring invalid value of %s in realm %s", name, realm.getName());
        }
    }
}
