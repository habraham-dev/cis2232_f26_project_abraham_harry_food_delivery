package info.hccis.squash.rest;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import graphql.ExecutionInput;
import graphql.ExecutionResult;
import graphql.GraphQL;
import graphql.schema.DataFetchingEnvironment;
import graphql.schema.GraphQLSchema;
import graphql.schema.idl.RuntimeWiring;
import graphql.schema.idl.SchemaGenerator;
import graphql.schema.idl.SchemaParser;
import graphql.schema.idl.TypeDefinitionRegistry;
import info.hccis.squash.bo.FoodDeliveryOrderBO;
import info.hccis.squash.exception.AllAttributesNeededException;
import info.hccis.squash.jpa.entity.FoodDeliveryOrder;
import info.hccis.squash.repositories.FoodDeliveryOrderRepository;
import io.swagger.v3.oas.annotations.Hidden;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * GraphQL endpoint to view and add food delivery orders.
 *
 * Full address: http://localhost:8080/api/graphql (POST)
 *
 * The caller sends JSON like: {"query": "{ orders { orderId customerName } }"}
 * The schema (what can be asked for) is in resources/graphql/schema.graphqls
 *
 * - Query orders            : view all orders
 * - Query order(orderId)    : view one order
 * - Mutation addOrder(...)  : add an order
 *
 * Hidden from Swagger because GraphQL has its own test page
 * (Other / API menu: GraphQL).
 *
 * @author Harry Abraham
 * @since 20261207
 * Issue#7
 */
@Path("/graphql")
@Hidden
public class GraphQLService {

    private static final String SCHEMA_FILE = "/graphql/schema.graphqls";

    private final FoodDeliveryOrderRepository _fdor;

    /**
     * Spring gives this class the repository so it can use the database.
     *
     * @param fdor the food delivery order repository
     * @since 20261207
     * @author Harry Abraham
     */
    @Autowired
    public GraphQLService(FoodDeliveryOrderRepository fdor) {
        _fdor = fdor;
    }

    /**
     * Run a GraphQL query or mutation.
     *
     * @param requestJson JSON with "query" (and optional "variables")
     * @return 200 and the GraphQL result (data and/or errors), or 400 if no
     * query was sent
     * @since 20261207
     * @author Harry Abraham
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response execute(String requestJson) {

        Gson gson = new GsonBuilder().serializeNulls().create();

        //1. Read the request JSON.
        JsonObject request;
        try {
            request = gson.fromJson(requestJson, JsonObject.class);
        } catch (Exception e) {
            request = null;
        }
        if (request == null || !request.has("query") || request.get("query").isJsonNull()) {
            return Response.status(HttpURLConnection.HTTP_BAD_REQUEST)
                    .entity("{\"errors\":[{\"message\":\"Send JSON with a query, example: {\\\"query\\\": \\\"{ orders { orderId } }\\\"}\"}]}")
                    .build();
        }

        String query = request.get("query").getAsString();

        Map<String, Object> variables = new HashMap<>();
        JsonElement variablesJson = request.get("variables");
        if (variablesJson != null && variablesJson.isJsonObject()) {
            Type mapType = new TypeToken<Map<String, Object>>() {
            }.getType();
            variables = gson.fromJson(variablesJson, mapType);
        }

        String operationName = null;
        JsonElement operationNameJson = request.get("operationName");
        if (operationNameJson != null && !operationNameJson.isJsonNull()) {
            operationName = operationNameJson.getAsString();
        }

        //2. Run it.
        ExecutionInput executionInput = ExecutionInput.newExecutionInput()
                .query(query)
                .variables(variables)
                .operationName(operationName)
                .build();
        ExecutionResult executionResult = buildGraphQL().execute(executionInput);

        //3. Send back the result (GraphQL always answers 200 with data/errors).
        return Response.status(HttpURLConnection.HTTP_OK)
                .entity(gson.toJson(executionResult.toSpecification())).build();
    }

    /**
     * Build the GraphQL engine: read the schema and connect each field to the
     * code that gets the data (a "data fetcher").
     */
    private GraphQL buildGraphQL() {

        TypeDefinitionRegistry typeRegistry = new SchemaParser().parse(readSchema());

        RuntimeWiring wiring = RuntimeWiring.newRuntimeWiring()
                .type("Query", builder -> builder
                        .dataFetcher("orders", env -> (ArrayList<FoodDeliveryOrder>) _fdor.findAll())
                        .dataFetcher("order", env -> {
                            Integer orderId = env.getArgument("orderId");
                            return _fdor.findById(orderId).orElse(null);
                        }))
                .type("Mutation", builder -> builder
                        .dataFetcher("addOrder", env -> addOrder(env)))
                .build();

        GraphQLSchema schema = new SchemaGenerator().makeExecutableSchema(typeRegistry, wiring);
        return GraphQL.newGraphQL(schema).build();
    }

    /**
     * The addOrder mutation: build the order, check it with the same rules as
     * the REST service, calculate the costs and save it.
     */
    private FoodDeliveryOrder addOrder(DataFetchingEnvironment env) throws AllAttributesNeededException {

        FoodDeliveryOrder order = new FoodDeliveryOrder();
        order.setCustomerName(env.getArgument("customerName"));
        order.setRestaurantName(env.getArgument("restaurantName"));
        order.setFoodSubtotal(toDouble(env.getArgument("foodSubtotal")));
        order.setDeliveryDistance(toDouble(env.getArgument("deliveryDistance")));
        order.setTipAmount(toDouble(env.getArgument("tipAmount")));

        //Same checks as the REST POST service (throws if anything is wrong).
        FoodDeliveryOrderService.validate(order);

        FoodDeliveryOrderBO foodDeliveryOrderBO = new FoodDeliveryOrderBO();
        foodDeliveryOrderBO.processCost(order);

        return _fdor.save(order);
    }

    /**
     * GraphQL Float values arrive as numbers; turn one into a Double.
     */
    private Double toDouble(Object value) {
        if (value == null) {
            return null;
        }
        return ((Number) value).doubleValue();
    }

    /**
     * Read the schema file from resources/graphql/schema.graphqls.
     */
    private String readSchema() {
        try (InputStream inputStream = GraphQLService.class.getResourceAsStream(SCHEMA_FILE);
                BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            return reader.lines().collect(Collectors.joining("\n"));
        } catch (Exception e) {
            throw new RuntimeException("Could not read the GraphQL schema " + SCHEMA_FILE, e);
        }
    }
}
