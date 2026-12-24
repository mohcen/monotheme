package io.github.mohcen.monotheme;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;

public class BrandResource {

    private final KeycloakSession session;

    BrandResource(KeycloakSession session) {
        this.session = session;
    }

    @GET
    @Path("brand.css")
    public Response css(@QueryParam("client") String client, @HeaderParam(HttpHeaders.IF_NONE_MATCH) String known) {
        Brand brand = brand(client);
        String logoPath = brand.settings().logo() == null ? null
                : session.getContext().getUri().getAbsolutePath().resolve("logo").getRawPath() + brand.logoQuery(client);
        String layout = Brand.file(session, BrandCss.file(BrandCss.layout(brand.settings(), brand.preset())));
        byte[] css = (brand.preset() + layout + BrandCss.render(brand.settings(), logoPath)).getBytes(StandardCharsets.UTF_8);
        return respond(css, "text/css;charset=UTF-8", known);
    }

    @GET
    @Path("logo")
    public Response logo(@QueryParam("client") String client, @HeaderParam(HttpHeaders.IF_NONE_MATCH) String known) {
        Logo logo = brand(client).settings().logo();
        if (logo == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return respond(logo.data(), logo.contentType(), known);
    }

    @GET
    @Path("icon")
    public Response icon(@QueryParam("client") String client, @HeaderParam(HttpHeaders.IF_NONE_MATCH) String known) {
        Brand brand = brand(client);
        BrandSettings settings = brand.settings();
        if (settings.icon() == null && settings.iconUrl() != null) {
            return Response.temporaryRedirect(URI.create(settings.iconUrl())).header(HttpHeaders.CACHE_CONTROL, "public, no-cache").build();
        }
        Logo icon = settings.icon() != null ? settings.icon() : brand.generatedIcon();
        return respond(icon.data(), icon.contentType(), known);
    }

    private Brand brand(String client) {
        RealmModel realm = session.getContext().getRealm();
        return Brand.of(session, realm, client == null ? null : realm.getClientByClientId(client));
    }

    private Response respond(byte[] body, String type, String known) {
        String tag = '"' + Brand.hash(body) + '"';
        Response.ResponseBuilder response = known != null && known.contains(tag)
                ? Response.notModified()
                : Response.ok(body).header(HttpHeaders.CONTENT_TYPE, type);
        return response
                .header(HttpHeaders.ETAG, tag)
                .header(HttpHeaders.CACHE_CONTROL, "public, no-cache")
                .header("X-Content-Type-Options", "nosniff")
                .header("Content-Security-Policy", "default-src 'none'; sandbox")
                .build();
    }
}
