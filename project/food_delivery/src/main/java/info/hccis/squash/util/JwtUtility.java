package info.hccis.squash.util;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.ResourceBundle;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Creates and checks JWT (JSON Web Token) tokens for the OAuth secured REST
 * service.
 *
 * A JWT has three parts separated by dots: header.payload.signature
 * - header: which signing method is used (HS256)
 * - payload: who the token is for (sub), when it was made (iat) and when it
 * expires (exp)
 * - signature: a code made from the header + payload + our secret key. If
 * anyone changes the token, the signature no longer matches.
 *
 * The client id, client secret and signing key are read from
 * application.properties (same way FoodDeliveryOrderDAO reads the database
 * settings).
 *
 * @author Harry Abraham
 * @since 20261207
 * Issue#7
 */
public class JwtUtility {

    private static final String ALGORITHM = "HmacSHA256";
    private static final String ISSUER = "food_delivery";

    /**
     * Read one setting from application.properties.
     */
    private static String getSetting(String key) {
        ResourceBundle rb = ResourceBundle.getBundle("application");
        return rb.getString(key);
    }

    /**
     * How long a token lasts, in seconds (jwt.expiry.seconds).
     *
     * @return number of seconds
     * @since 20261207
     * @author Harry Abraham
     */
    public static int getExpirySeconds() {
        try {
            return Integer.parseInt(getSetting("jwt.expiry.seconds"));
        } catch (Exception e) {
            return 3600;
        }
    }

    /**
     * Check the client id and client secret (OAuth client credentials).
     *
     * @param clientId the client id sent by the caller
     * @param clientSecret the client secret sent by the caller
     * @return true if both match application.properties
     * @since 20261207
     * @author Harry Abraham
     */
    public static boolean isValidClient(String clientId, String clientSecret) {
        if (clientId == null || clientSecret == null) {
            return false;
        }
        return clientId.equals(getSetting("oauth.client.id"))
                && clientSecret.equals(getSetting("oauth.client.secret"));
    }

    /**
     * Make a new signed token.
     *
     * @param subject who the token is for (the client id)
     * @return the token as text (header.payload.signature)
     * @since 20261207
     * @author Harry Abraham
     */
    public static String createToken(String subject) {

        long now = System.currentTimeMillis() / 1000;

        JsonObject header = new JsonObject();
        header.addProperty("alg", "HS256");
        header.addProperty("typ", "JWT");

        JsonObject payload = new JsonObject();
        payload.addProperty("sub", subject);
        payload.addProperty("iss", ISSUER);
        payload.addProperty("iat", now);
        payload.addProperty("exp", now + getExpirySeconds());

        String headerPart = base64Url(header.toString().getBytes(StandardCharsets.UTF_8));
        String payloadPart = base64Url(payload.toString().getBytes(StandardCharsets.UTF_8));
        String signaturePart = sign(headerPart + "." + payloadPart);

        return headerPart + "." + payloadPart + "." + signaturePart;
    }

    /**
     * Check a token: right format, signature matches, made by us, not expired.
     *
     * @param token the token sent by the caller
     * @return true only if the token is valid
     * @since 20261207
     * @author Harry Abraham
     */
    public static boolean isValidToken(String token) {

        if (token == null || token.trim().isEmpty()) {
            return false;
        }

        try {
            String[] parts = token.trim().split("\\.");
            if (parts.length != 3) {
                return false;
            }

            //1. The signature must match what we would make with our secret key.
            String expectedSignature = sign(parts[0] + "." + parts[1]);
            if (!MessageDigest.isEqual(expectedSignature.getBytes(StandardCharsets.UTF_8),
                    parts[2].getBytes(StandardCharsets.UTF_8))) {
                return false;
            }

            Gson gson = new Gson();

            //2. The header must say HS256 (the method we use).
            String headerJson = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
            JsonObject header = gson.fromJson(headerJson, JsonObject.class);
            if (!"HS256".equals(header.get("alg").getAsString())) {
                return false;
            }

            //3. It must be made by us and not be expired.
            String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
            JsonObject payload = gson.fromJson(payloadJson, JsonObject.class);
            if (!ISSUER.equals(payload.get("iss").getAsString())) {
                return false;
            }
            long now = System.currentTimeMillis() / 1000;
            return payload.get("exp").getAsLong() > now;

        } catch (Exception e) {
            //Anything that cannot be read is not a valid token.
            return false;
        }
    }

    /**
     * Get the token out of a header like "Bearer abc.def.ghi".
     *
     * @param authorizationHeader the Authorization header value
     * @return the token, or null if the header is missing or not Bearer
     * @since 20261207
     * @author Harry Abraham
     */
    public static String getTokenFromHeader(String authorizationHeader) {
        if (authorizationHeader == null) {
            return null;
        }
        String header = authorizationHeader.trim();
        if (header.length() > 7 && header.substring(0, 7).equalsIgnoreCase("Bearer ")) {
            return header.substring(7).trim();
        }
        return null;
    }

    /**
     * Make the signature for some text using HMAC SHA-256 and our secret key.
     */
    private static String sign(String data) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            byte[] key = getSetting("jwt.secret").getBytes(StandardCharsets.UTF_8);
            mac.init(new SecretKeySpec(key, ALGORITHM));
            return base64Url(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new RuntimeException("Could not sign the token: " + e.getMessage(), e);
        }
    }

    /**
     * Base64 URL encoding without padding (the format JWT uses).
     */
    private static String base64Url(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
