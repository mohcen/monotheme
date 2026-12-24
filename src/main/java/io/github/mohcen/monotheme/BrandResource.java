package io.github.mohcen.monotheme;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.jboss.logging.Logger;
import org.keycloak.models.ClientModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;

public class BrandResource {

    private static final Logger LOG = Logger.getLogger(BrandResource.class);
    private static final Set<String> REPORTED = ConcurrentHashMap.newKeySet();

    private final KeycloakSession session;

    BrandResource(KeycloakSession session) {
        this.session = session;
    }

    @GET
    @Path("brand.css")
    public Response css(@QueryParam("client") String client, @HeaderParam(HttpHeaders.IF_NONE_MATCH) String known) {
        BrandSettings brand = settings(client);
        String logoPath = brand.logo() == null ? null
                : session.getContext().getUri().getAbsolutePath().resolve("logo").getRawPath() + "?v=" + hash(brand.logo().data())
                + (client == null ? "" : "&client=" + URLEncoder.encode(client, StandardCharsets.UTF_8));
        byte[] css = BrandCss.render(brand, logoPath).getBytes(StandardCharsets.UTF_8);
        return respond(css, "text/css;charset=UTF-8", known);
    }

    @GET
    @Path("logo")
    public Response logo(@QueryParam("client") String client, @HeaderParam(HttpHeaders.IF_NONE_MATCH) String known) {
        Logo logo = settings(client).logo();
        if (logo == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return respond(logo.data(), logo.contentType(), known);
    }

    private Response respond(byte[] body, String type, String known) {
        String tag = '"' + hash(body) + '"';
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

    private BrandSettings settings(String clientId) {
        RealmModel realm = session.getContext().getRealm();
        ClientModel client = clientId == null ? null : realm.getClientByClientId(clientId);
        return BrandSettings.resolve(client == null ? key -> null : client::getAttribute, realm::getAttribute, System::getenv, name -> {
            if (REPORTED.add(realm.getId() + "/" + name)) {
                LOG.warnf("monotheme: ignoring invalid value of %s in realm %s", name, realm.getName());
            }
        });
    }

    private static String hash(byte[] data) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(data);
            return HexFormat.of().formatHex(digest, 0, 8);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
