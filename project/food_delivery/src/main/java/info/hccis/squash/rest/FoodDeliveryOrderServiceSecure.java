package info.hccis.squash.rest;

import info.hccis.squash.jpa.entity.FoodDeliveryOrder;
import info.hccis.squash.repositories.FoodDeliveryOrderRepository;
import info.hccis.squash.util.JwtUtility;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.net.HttpURLConnection;
import java.util.ArrayList;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Secured REST service for food delivery orders. Gives the same list as the
 * "get all" service, but only to a caller that sends a valid OAuth JWT token.
 * Based on the class example SquashMatchServiceSecure (a secured copy of the
 * get all service).
 *
 * Full address of this service:
 * http://localhost:8080/api/FoodDeliveryOrderServiceSecure/orders
 *
 * The caller must send the header Authorization: Bearer [token]
 * A token comes from POST /api/OAuthService/token
 *
 * @author Harry Abraham
 * @since 20261211
 * Issue#7
 */
@Path("/FoodDeliveryOrderServiceSecure/orders")
@Tag(name = "Food Delivery Orders (secured)", description = "Get all orders - needs a valid JWT token")
public class FoodDeliveryOrderServiceSecure {

    private final FoodDeliveryOrderRepository _fdor;

    /**
     * Spring gives this class the repository so it can use the database.
     *
     * @param fdor the food delivery order repository
     * @since 20261211
     * @author Harry Abraham
     */
    @Autowired
    public FoodDeliveryOrderServiceSecure(FoodDeliveryOrderRepository fdor) {
        _fdor = fdor;
    }

    /**
     * Get all orders. This service is SECURED: the caller must send a valid
     * JWT token in the header Authorization: Bearer [token]
     *
     * @param authorization the Authorization header sent by the caller
     * @return 200 and the list of orders, 401 if the token is missing or
     * invalid, or 404 if there are no orders
     * @since 20261211
     * @author Harry Abraham
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Get all orders (secured - needs a valid JWT token)",
            responses = {
                @ApiResponse(responseCode = "200", description = "List of all orders"),
                @ApiResponse(responseCode = "401", description = "Token missing, invalid or expired"),
                @ApiResponse(responseCode = "404", description = "There are no orders")})
    public Response getAll(@Parameter(hidden = true) @HeaderParam("Authorization") String authorization) {

        //Security check first: no valid token = no orders.
        String token = JwtUtility.getTokenFromHeader(authorization);
        if (!JwtUtility.isValidToken(token)) {
            System.out.println("Secured get all refused: missing or invalid token.");
            return Response.status(HttpURLConnection.HTTP_UNAUTHORIZED)
                    .header("WWW-Authenticate", "Bearer")
                    .entity("A valid token is required. Get one from /api/OAuthService/token").build();
        }

        ArrayList<FoodDeliveryOrder> orders = new ArrayList<>();
        for (FoodDeliveryOrder current : _fdor.findAll()) {
            orders.add(current);
        }

        if (orders.isEmpty()) {
            return Response.status(HttpURLConnection.HTTP_NOT_FOUND).build();
        }

        return Response.status(HttpURLConnection.HTTP_OK).entity(orders).build();
    }
}
