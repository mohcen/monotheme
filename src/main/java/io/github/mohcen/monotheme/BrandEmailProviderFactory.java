package io.github.mohcen.monotheme;

import org.keycloak.email.EmailTemplateProvider;
import org.keycloak.email.freemarker.FreeMarkerEmailTemplateProviderFactory;
import org.keycloak.models.KeycloakSession;

public class BrandEmailProviderFactory extends FreeMarkerEmailTemplateProviderFactory {

    @Override
    public String getId() {
        return "monotheme";
    }

    @Override
    public int order() {
        return 10;
    }

    @Override
    public EmailTemplateProvider create(KeycloakSession session) {
        return new BrandEmailProvider(session);
    }
}
