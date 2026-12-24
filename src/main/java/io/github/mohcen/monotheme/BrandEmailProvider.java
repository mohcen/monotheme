package io.github.mohcen.monotheme;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.jboss.logging.Logger;
import org.keycloak.email.EmailException;
import org.keycloak.email.freemarker.FreeMarkerEmailTemplateProvider;
import org.keycloak.models.ClientModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;

class BrandEmailProvider extends FreeMarkerEmailTemplateProvider {

    private static final Logger LOG = Logger.getLogger(BrandEmailProvider.class);

    BrandEmailProvider(KeycloakSession session) {
        super(session);
    }

    @Override
    protected EmailTemplate processTemplate(String subjectKey, List<Object> subjectAttributes, String template,
                                            Map<String, Object> attributes) throws EmailException {
        Map<String, Object> branded = new HashMap<>(attributes);
        try {
            branded.put("mono", brand());
        } catch (RuntimeException e) {
            LOG.warnf("monotheme: email without branding: %s", e.getMessage());
        }
        return super.processTemplate(subjectKey, subjectAttributes, template, branded);
    }

    private Map<String, Object> brand() {
        RealmModel target = realm != null ? realm : session.getContext().getRealm();
        ClientModel client = session.getContext().getClient();
        if (client != null && !target.equals(client.getRealm())) {
            client = null;
        }
        Brand brand = Brand.of(session, target, client);
        Map<String, Object> values = new HashMap<>();
        values.put("primary", brand.primary().hex());
        values.put("onPrimary", brand.primary().textOn().hex());
        values.put("link", brand.primary().readableOn(Color.WHITE).hex());
        values.put("darkLink", brand.primary().readableOn(Color.parse("#16161f")).hex());
        values.put("radius", brand.settings().radius() == null ? 12 : brand.settings().radius());
        values.put("showName", !Boolean.FALSE.equals(brand.settings().showName()));
        values.put("logo", logo(brand, target, client));
        return values;
    }

    private String logo(Brand brand, RealmModel target, ClientModel client) {
        BrandSettings settings = brand.settings();
        if (settings.logo() == null) {
            return settings.logoUrl() == null ? "" : settings.logoUrl();
        }
        if (settings.logo().contentType().contains("svg")) {
            return "";
        }
        try {
            String base = session.getContext().getUri().getBaseUri().toString();
            return base + (base.endsWith("/") ? "" : "/") + "realms/"
                    + URLEncoder.encode(target.getName(), StandardCharsets.UTF_8).replace("+", "%20") + "/monotheme/logo"
                    + brand.logoQuery(client == null ? null : client.getClientId());
        } catch (RuntimeException e) {
            return "";
        }
    }
}
