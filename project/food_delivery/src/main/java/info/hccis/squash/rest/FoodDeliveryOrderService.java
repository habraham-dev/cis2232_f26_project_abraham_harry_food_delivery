package info.hccis.squash.rest;

import com.google.gson.Gson;
import info.hccis.squash.bo.FoodDeliveryOrderBO;
import info.hccis.squash.bo.FoodDeliveryOrderValidationBO;
import info.hccis.squash.exception.AllAttributesNeededException;
import info.hccis.squash.jpa.entity.FoodDeliveryOrder;
import info.hccis.squash.repositories.FoodDeliveryOrderRepository;
import info.hccis.squash.util.JwtUtility;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.net.HttpURLConnection;
import java.util.ArrayList;
import java.util.Optional;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * REST web service for food delivery orders.
 *
 * Follows the same path standard as the class example
 * (SkillsAssessmentService): /api/[Entity]Service/[entities]
 *
 * Full address of this service:
 * http://localhost:8080/api/FoodDeliveryOrderService/orders
 *
 * Services:
 * GET    /orders        - get all orders
 * GET    /orders/{id}   - get one order
 * DELETE /orders/{id}   - delete one order (secured: needs a valid JWT token)
 * POST   /orders        - add an order (400 Bad Request if the data is invalid)
 * PUT    /orders/{id}   - update an order (400 Bad Request if the data is invalid)
 *
 * A secured copy of "get all" is in FoodDeliveryOrderServiceSecure.
 *
 * @author Harry Abraham
 * @since 20261207
 * Issue#7
 * @modified 20261211 Harry Abraham Issue#7 Added the update (PUT) service from
 * the S4/S5/A4 demo checklist. Issue#8 The business rules
 * (FoodDeliveryOrderValidationBO) are now also checked when an order is added
 * or updated through the API.
 */
@Path("/FoodDeliveryOrderService/orders")
@Tag(name = "Food Delivery Orders", description = "Get, add and delete food delivery orders")
public class FoodDeliveryOrderService {

    private final FoodDeliveryOrderRepository _fdor;

    /**
     * Spring gives this class the repository so it can use the database.
     *
     * @param fdor the food delivery order repository
     * @since 20261207
     * @author Harry Abraham
     */
    @Autowired
    public FoodDeliveryOrderService(FoodDeliveryOrderRepository fdor) {
        _fdor = fdor;
    }

    /**
     * Get all orders.
     *
     * @return 200 and the list of orders, or 404 if there are no orders
     * @since 20261207
     * @author Harry Abraham
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Get all orders",
            responses = {
                @ApiResponse(responseCode = "200", description = "List of all orders"),
                @ApiResponse(responseCode = "404", description = "There are no orders")})
    public Response getAll() {

        ArrayList<FoodDeliveryOrder> orders = (ArrayList<FoodDeliveryOrder>) _fdor.findAll();

        if (orders == null || orders.isEmpty()) {
            return Response.status(HttpURLConnection.HTTP_NOT_FOUND).build();
        } else {
            return Response
                    .status(HttpURLConnection.HTTP_OK)
                    .entity(orders).build();
        }
    }

    /**
     * Get one order by its id.
     *
     * @param id the order id from the address (example: /orders/5)
     * @return 200 and the order, or 404 if no order has that id
     * @since 20261207
     * @author Harry Abraham
     */
    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Get one order by its id",
            responses = {
                @ApiResponse(responseCode = "200", description = "The order"),
                @ApiResponse(responseCode = "404", description = "No order has that id")})
    public Response getOrderById(@PathParam("id") Integer id) {

        Optional<FoodDeliveryOrder> orderFound = _fdor.findById(id);

        if (!orderFound.isPresent()) {
            return Response.status(HttpURLConnection.HTTP_NOT_FOUND).build();
        } else {
            return Response
                    .status(HttpURLConnection.HTTP_OK)
                    .entity(orderFound.get()).build();
        }
    }

    /**
     * Delete one order by its id. This service is SECURED: the caller must
     * send a valid JWT token (from /api/OAuthService/token) in the header
     * Authorization: Bearer [token]
     *
     * @param id the order id from the address (example: /orders/5)
     * @param authorization the Authorization header sent by the caller
     * @return 204 if it was deleted, 401 if the token is missing or invalid,
     * or 404 if no order has that id
     * @since 20261207
     * @author Harry Abraham
     */
    @DELETE
    @Path("/{id}")
    @Produces(MediaType.TEXT_PLAIN)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Delete one order (secured - needs a valid JWT token)",
            responses = {
                @ApiResponse(responseCode = "204", description = "The order was deleted"),
                @ApiResponse(responseCode = "401", description = "Token missing, invalid or expired"),
                @ApiResponse(responseCode = "404", description = "No order has that id")})
    public Response delete(@PathParam("id") Integer id,
            @Parameter(hidden = true) @HeaderParam("Authorization") String authorization) {

        //Security check first: no valid token = no delete.
        String token = JwtUtility.getTokenFromHeader(authorization);
        if (!JwtUtility.isValidToken(token)) {
            System.out.println("Delete refused for order " + id + ": missing or invalid token.");
            return Response.status(HttpURLConnection.HTTP_UNAUTHORIZED)
                    .header("WWW-Authenticate", "Bearer")
                    .entity("A valid token is required. Get one from /api/OAuthService/token").build();
        }

        if (!_fdor.existsById(id)) {
            return Response.status(HttpURLConnection.HTTP_NOT_FOUND).build();
        }

        _fdor.deleteById(id);
        return Response.status(HttpURLConnection.HTTP_NO_CONTENT).build();
    }

    /**
     * Add a new order.
     *
     * @param orderJson the order sent by the caller, as JSON text
     * @return 201 and the saved order (with its new id and calculated costs),
     * or 400 Bad Request if any value is missing or invalid
     * @since 20261207
     * @author Harry Abraham
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Add a new order (delivery fee and total cost are calculated for you)",
            responses = {
                @ApiResponse(responseCode = "201", description = "The order was added"),
                @ApiResponse(responseCode = "400", description = "A value is missing or invalid")})
    public Response create(
            @RequestBody(description = "The order to add", required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON,
                            schema = @Schema(implementation = FoodDeliveryOrder.class),
                            examples = {
                                @ExampleObject(name = "Valid order",
                                        value = "{\"customerName\":\"Harry\",\"restaurantName\":\"Pizza Delight\","
                                        + "\"foodSubtotal\":25.0,\"deliveryDistance\":4.0,\"tipAmount\":3.0}"),
                                @ExampleObject(name = "Invalid order (no customer, negative tip)",
                                        value = "{\"restaurantName\":\"Pizza Delight\","
                                        + "\"foodSubtotal\":25.0,\"deliveryDistance\":4.0,\"tipAmount\":-3.0}")}))
            String orderJson) {
        try {
            String temp = save(orderJson);
            return Response.status(HttpURLConnection.HTTP_CREATED).entity(temp)
                    .header("Access-Control-Allow-Origin", "*")
                    .header("Access-Control-Allow-Methods", "GET, POST, DELETE, PUT").build();
        } catch (AllAttributesNeededException aane) {
            //Data was missing or invalid (example: no customer name, negative tip).
            System.out.println("Invalid data sent when adding an order: " + aane.getMessage());
            return Response.status(HttpURLConnection.HTTP_BAD_REQUEST).entity(aane.getMessage()).build();
        } catch (Exception e) {
            //The JSON itself could not be read (example: "abc" where a number belongs).
            System.out.println("Exception happened adding an order: " + e.getMessage());
            return Response.status(HttpURLConnection.HTTP_BAD_REQUEST).entity("Invalid order data: " + e.getMessage()).build();
        }
    }

    /**
     * Update an existing order. The order with this id is replaced by the
     * values sent, and the delivery fee and total cost are calculated again.
     *
     * @param id the order id from the address (example: /orders/5)
     * @param orderJson the new values for the order, as JSON text
     * @return 200 and the updated order, 400 Bad Request if any value is
     * missing or invalid, or 404 if no order has that id
     * @since 20261211
     * @author Harry Abraham
     */
    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Update an order (delivery fee and total cost are calculated again)",
            responses = {
                @ApiResponse(responseCode = "200", description = "The order was updated"),
                @ApiResponse(responseCode = "400", description = "A value is missing or invalid"),
                @ApiResponse(responseCode = "404", description = "No order has that id")})
    public Response update(@PathParam("id") Integer id,
            @RequestBody(description = "The new values for the order", required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON,
                            schema = @Schema(implementation = FoodDeliveryOrder.class),
                            examples = {
                                @ExampleObject(name = "Valid update (tip changed to 5.00)",
                                        value = "{\"customerName\":\"Harry\",\"restaurantName\":\"Pizza Delight\","
                                        + "\"foodSubtotal\":25.0,\"deliveryDistance\":4.0,\"tipAmount\":5.0}")}))
            String orderJson) {

        if (id == null || !_fdor.existsById(id)) {
            return Response.status(HttpURLConnection.HTTP_NOT_FOUND).build();
        }

        try {
            Gson gson = new Gson();
            FoodDeliveryOrder order = gson.fromJson(orderJson, FoodDeliveryOrder.class);

            //Stop here (before the database) if anything is missing or wrong.
            validate(order);

            //The id in the address decides which order is changed.
            order.setOrderId(id);

            FoodDeliveryOrderBO foodDeliveryOrderBO = new FoodDeliveryOrderBO();
            foodDeliveryOrderBO.processCost(order);

            order = _fdor.save(order);

            return Response.status(HttpURLConnection.HTTP_OK).entity(gson.toJson(order))
                    .header("Access-Control-Allow-Origin", "*")
                    .header("Access-Control-Allow-Methods", "GET, POST, DELETE, PUT").build();
        } catch (AllAttributesNeededException aane) {
            System.out.println("Invalid data sent when updating order " + id + ": " + aane.getMessage());
            return Response.status(HttpURLConnection.HTTP_BAD_REQUEST).entity(aane.getMessage()).build();
        } catch (Exception e) {
            System.out.println("Exception happened updating order " + id + ": " + e.getMessage());
            return Response.status(HttpURLConnection.HTTP_BAD_REQUEST).entity("Invalid order data: " + e.getMessage()).build();
        }
    }

    /**
     * Turn the JSON into an order, check it, calculate the costs and save it.
     *
     * @param json the order as JSON text
     * @return the saved order as JSON text
     * @throws AllAttributesNeededException if any value is missing or invalid
     * @since 20261207
     * @author Harry Abraham
     */
    public String save(String json) throws AllAttributesNeededException {

        Gson gson = new Gson();
        FoodDeliveryOrder order = gson.fromJson(json, FoodDeliveryOrder.class);

        //Stop here (before the database) if anything is missing or wrong.
        validate(order);

        //POST always adds a new order, so let the database give it a new id.
        order.setOrderId(null);

        //Use the same business logic as the web page to calculate the costs.
        FoodDeliveryOrderBO foodDeliveryOrderBO = new FoodDeliveryOrderBO();
        foodDeliveryOrderBO.processCost(order);

        order = _fdor.save(order);

        return gson.toJson(order);
    }

    /**
     * Check that every value the caller must send is present and valid.
     * Same rules as the add form: names required (max 100 characters) and the
     * amounts required. Amounts also cannot be negative. Then the business
     * rules in FoodDeliveryOrderValidationBO are checked.
     *
     * Also used by the GraphQL addOrder mutation (GraphQLService).
     *
     * @param order the order to check
     * @throws AllAttributesNeededException listing every problem found
     * @since 20261207
     * @author Harry Abraham
     */
    public static void validate(FoodDeliveryOrder order) throws AllAttributesNeededException {

        if (order == null) {
            throw new AllAttributesNeededException("No order details were sent.");
        }

        String message = "";

        if (order.getCustomerName() == null || order.getCustomerName().trim().isEmpty()) {
            message += "Customer name is required. ";
        } else if (order.getCustomerName().length() > 100) {
            message += "Customer name must be 100 characters or less. ";
        }

        if (order.getRestaurantName() == null || order.getRestaurantName().trim().isEmpty()) {
            message += "Restaurant name is required. ";
        } else if (order.getRestaurantName().length() > 100) {
            message += "Restaurant name must be 100 characters or less. ";
        }

        if (order.getFoodSubtotal() == null) {
            message += "Food subtotal is required. ";
        } else if (order.getFoodSubtotal() < 0) {
            message += "Food subtotal cannot be negative. ";
        }

        if (order.getDeliveryDistance() == null) {
            message += "Delivery distance is required. ";
        } else if (order.getDeliveryDistance() < 0) {
            message += "Delivery distance cannot be negative. ";
        }

        if (order.getTipAmount() == null) {
            message += "Tip amount is required. ";
        } else if (order.getTipAmount() < 0) {
            message += "Tip amount cannot be negative. ";
        }

        //Issue#8 If all the values are there, also check the business rules
        //(same rules as the add/edit page).
        if (message.isEmpty()) {
            FoodDeliveryOrderValidationBO foodDeliveryOrderValidationBO = new FoodDeliveryOrderValidationBO();
            for (String error : foodDeliveryOrderValidationBO.validate(order)) {
                message += error + ". ";
            }
        }

        if (!message.isEmpty()) {
            throw new AllAttributesNeededException(message.trim());
        }
    }
}
