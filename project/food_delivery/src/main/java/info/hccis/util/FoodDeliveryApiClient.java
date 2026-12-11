package info.hccis.util;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

/**
 * Client that calls the Food Delivery REST API over HTTP, the same way any
 * other program would. Used by the Order API Client page to test the services.
 *
 * Based on the class example UtilityRest.getJsonFromRest (which only does GET).
 * This version also does POST and DELETE, reads the HTTP status code, and can
 * send a JWT token.
 *
 * @author Harry Abraham
 * @since 20261207
 * Issue#7
 */
public class FoodDeliveryApiClient {

    /**
     * Holds what came back from one call: the HTTP status code and the body.
     */
    public static class ApiResult {

        private final int status;
        private final String body;

        public ApiResult(int status, String body) {
            this.status = status;
            this.body = body;
        }

        public int getStatus() {
            return status;
        }

        public String getBody() {
            return body;
        }
    }

    /**
     * Base address of our API, for example http://localhost:8080/api
     */
    public static String getBaseUrl() {
        String port = "8080";
        try {
            port = ResourceBundle.getBundle("application").getString("server.port");
        } catch (Exception e) {
            //Use 8080 if the port is not set.
        }
        return "http://localhost:" + port + "/api";
    }

    public static String getOrdersUrl() {
        return getBaseUrl() + "/FoodDeliveryOrderService/orders";
    }

    public static String getTokenUrl() {
        return getBaseUrl() + "/OAuthService/token";
    }

    /**
     * GET all orders.
     */
    public static ApiResult getAll() {
        return send("GET", getOrdersUrl(), null, null, null);
    }

    /**
     * GET one order.
     */
    public static ApiResult getOne(int orderId) {
        return send("GET", getOrdersUrl() + "/" + orderId, null, null, null);
    }

    /**
     * POST (add) an order.
     *
     * @param orderJson the order as JSON text
     */
    public static ApiResult add(String orderJson) {
        return send("POST", getOrdersUrl(), orderJson, "application/json", null);
    }

    /**
     * DELETE an order (secured service).
     *
     * @param orderId the order to delete
     * @param token the JWT token, or null to send no token
     */
    public static ApiResult delete(int orderId, String token) {
        return send("DELETE", getOrdersUrl() + "/" + orderId, null, null, token);
    }

    /**
     * Ask the OAuth token service for a JWT token using the client id and
     * secret in application.properties.
     *
     * @return the token, or null if one could not be obtained
     */
    public static String getToken() {
        try {
            ResourceBundle rb = ResourceBundle.getBundle("application");
            String form = "grant_type=client_credentials"
                    + "&client_id=" + URLEncoder.encode(rb.getString("oauth.client.id"), "UTF-8")
                    + "&client_secret=" + URLEncoder.encode(rb.getString("oauth.client.secret"), "UTF-8");

            ApiResult result = send("POST", getTokenUrl(), form, "application/x-www-form-urlencoded", null);
            if (result.getStatus() != HttpURLConnection.HTTP_OK) {
                System.out.println("Could not get a token. Status: " + result.getStatus());
                return null;
            }
            JsonObject json = new Gson().fromJson(result.getBody(), JsonObject.class);
            return json.get("access_token").getAsString();
        } catch (Exception e) {
            System.out.println("Could not get a token: " + e.getMessage());
            return null;
        }
    }

    /**
     * Send one HTTP request and return the status code and body.
     *
     * @param method GET, POST or DELETE
     * @param urlString the full address
     * @param body text to send (or null)
     * @param contentType type of the body (or null)
     * @param token JWT token to send as "Authorization: Bearer token" (or null)
     */
    private static ApiResult send(String method, String urlString, String body, String contentType, String token) {

        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlString).openConnection();
            conn.setRequestMethod(method);
            conn.setRequestProperty("Accept", "*/*");

            if (token != null) {
                conn.setRequestProperty("Authorization", "Bearer " + token);
            }

            if (body != null) {
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", contentType);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(body.getBytes(StandardCharsets.UTF_8));
                }
            }

            int status = conn.getResponseCode();

            //Errors (400+) come back on the error stream instead of the input stream.
            InputStream inputStream = status >= 400 ? conn.getErrorStream() : conn.getInputStream();
            String responseBody = "";
            if (inputStream != null) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                    responseBody = reader.lines().collect(Collectors.joining("\n"));
                }
            }

            System.out.println("API call " + method + " " + urlString + " returned " + status);
            return new ApiResult(status, responseBody);

        } catch (Exception e) {
            System.out.println("API call failed: " + e.getMessage());
            return new ApiResult(0, "Could not call the API: " + e.getMessage());
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }
}
