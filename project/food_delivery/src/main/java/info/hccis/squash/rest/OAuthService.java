package info.hccis.squash.rest;

import com.google.gson.JsonObject;
import info.hccis.squash.util.JwtUtility;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.ws.rs.Consumes;
import javax.ws.rs.FormParam;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

/**
 * OAuth token service. A caller sends its client id and client secret (the
 * OAuth 2 "client credentials" grant) and gets back a JWT access token. The
 * token is then sent in the Authorization header to use the secured service
 * (DELETE /api/FoodDeliveryOrderService/orders/{id}).
 *
 * Full address: http://localhost:8080/api/OAuthService/token
 *
 * Body (form, x-www-form-urlencoded):
 * grant_type=client_credentials
 * client_id=[oauth.client.id from application.properties]
 * client_secret=[oauth.client.secret from application.properties]
 *
 * The client id and secret can also be sent as a Basic Authorization header
 * (this is what Postman's OAuth 2.0 "Get New Access Token" button does).
 *
 * @author Harry Abraham
 * @since 20261207
 * Issue#7
 */
@Path("/OAuthService")
@Tag(name = "OAuth", description = "Get a JWT access token for the secured services")
public class OAuthService {

    /**
     * Give a JWT access token to a client with a valid id and secret.
     *
     * @param grantType must be client_credentials
     * @param clientId the client id
     * @param clientSecret the client secret
     * @param authorization optional Basic header holding id:secret
     * @return 200 and the token, 400 for a wrong grant type, 401 for a wrong
     * client id or secret
     * @since 20261207
     * @author Harry Abraham
     */
    @POST
    @Path("/token")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Get an access token (OAuth 2 client credentials)",
            responses = {
                @ApiResponse(responseCode = "200", description = "The access token"),
                @ApiResponse(responseCode = "400", description = "grant_type is not client_credentials"),
                @ApiResponse(responseCode = "401", description = "Wrong client id or client secret")})
    public Response getToken(@FormParam("grant_type") String grantType,
            @FormParam("client_id") String clientId,
            @FormParam("client_secret") String clientSecret,
            @Parameter(hidden = true) @HeaderParam("Authorization") String authorization) {

        //If the id/secret were not in the form, look for them in a Basic header.
        if ((clientId == null || clientSecret == null) && authorization != null
                && authorization.trim().toLowerCase().startsWith("basic ")) {
            try {
                String decoded = new String(Base64.getDecoder().decode(authorization.trim().substring(6).trim()),
                        StandardCharsets.UTF_8);
                int colon = decoded.indexOf(':');
                if (colon > 0) {
                    clientId = decoded.substring(0, colon);
                    clientSecret = decoded.substring(colon + 1);
                }
            } catch (IllegalArgumentException e) {
                //Not valid Base64, leave the id/secret empty.
            }
        }

        if (!"client_credentials".equals(grantType)) {
            return error(HttpURLConnection.HTTP_BAD_REQUEST, "unsupported_grant_type",
                    "grant_type must be client_credentials");
        }

        if (!JwtUtility.isValidClient(clientId, clientSecret)) {
            System.out.println("Token refused: wrong client id or secret.");
            return error(HttpURLConnection.HTTP_UNAUTHORIZED, "invalid_client",
                    "Wrong client id or client secret");
        }

        String token = JwtUtility.createToken(clientId);

        JsonObject result = new JsonObject();
        result.addProperty("access_token", token);
        result.addProperty("token_type", "Bearer");
        result.addProperty("expires_in", JwtUtility.getExpirySeconds());

        return Response.status(HttpURLConnection.HTTP_OK).entity(result.toString()).build();
    }

    /**
     * Build an OAuth style error response.
     */
    private Response error(int status, String error, String description) {
        JsonObject result = new JsonObject();
        result.addProperty("error", error);
        result.addProperty("error_description", description);
        return Response.status(status).entity(result.toString()).build();
    }
}
