package info.hccis.squash.controllers;

import com.google.gson.Gson;
import info.hccis.squash.entity.ApiClientOrderInput;
import info.hccis.squash.jpa.entity.FoodDeliveryOrder;
import info.hccis.util.FoodDeliveryApiClient;
import info.hccis.util.FoodDeliveryApiClient.ApiResult;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Client application pages used to test the Food Delivery web services.
 *
 * - /callapi/orders  : calls the REST API (get all, get one, add, delete)
 * - /callapi/graphql : sends GraphQL queries/mutations to /api/graphql
 *
 * Based on the class example CallApiController (pirate translator), which
 * calls an API and shows the result on a page.
 *
 * @author Harry Abraham
 * @since 20261207
 * Issue#7
 */
@Controller
@RequestMapping("/callapi")
public class FoodDeliveryApiClientController {

    private static final String VIEW = "callapi/orders";

    /**
     * Send the user to the Order API Client page.
     *
     * @since 20261207
     * @author Harry Abraham
     */
    @RequestMapping("/orders")
    public String orders(Model model) {
        model.addAttribute("clientInput", new ApiClientOrderInput());
        model.addAttribute("ordersUrl", FoodDeliveryApiClient.getOrdersUrl());
        return VIEW;
    }

    /**
     * Call GET /orders (get all).
     *
     * @since 20261207
     * @author Harry Abraham
     */
    @RequestMapping("/orders/getall")
    public String getAll(Model model, @ModelAttribute("clientInput") ApiClientOrderInput clientInput) {

        ApiResult result = FoodDeliveryApiClient.getAll();

        List<FoodDeliveryOrder> orders = new ArrayList<>();
        if (result.getStatus() == 200) {
            orders = Arrays.asList(new Gson().fromJson(result.getBody(), FoodDeliveryOrder[].class));
        }

        return showResult(model, clientInput, "GET " + FoodDeliveryApiClient.getOrdersUrl(), result, orders);
    }

    /**
     * Call GET /orders/{id} (get one).
     *
     * @since 20261207
     * @author Harry Abraham
     */
    @RequestMapping("/orders/getone")
    public String getOne(Model model, @ModelAttribute("clientInput") ApiClientOrderInput clientInput) {

        if (clientInput.getOrderId() == null) {
            model.addAttribute("message", "Please enter an Order ID.");
            return showResult(model, clientInput, null, null, new ArrayList<FoodDeliveryOrder>());
        }

        ApiResult result = FoodDeliveryApiClient.getOne(clientInput.getOrderId());

        List<FoodDeliveryOrder> orders = new ArrayList<>();
        if (result.getStatus() == 200) {
            orders.add(new Gson().fromJson(result.getBody(), FoodDeliveryOrder.class));
        }

        return showResult(model, clientInput,
                "GET " + FoodDeliveryApiClient.getOrdersUrl() + "/" + clientInput.getOrderId(), result, orders);
    }

    /**
     * Call POST /orders (add). Empty fields are left out on purpose, so the
     * API's 400 Bad Request can be tested by leaving something blank or
     * typing a negative number.
     *
     * @since 20261207
     * @author Harry Abraham
     */
    @RequestMapping("/orders/add")
    public String add(Model model, @ModelAttribute("clientInput") ApiClientOrderInput clientInput) {

        FoodDeliveryOrder order = new FoodDeliveryOrder();
        order.setCustomerName(clientInput.getCustomerName());
        order.setRestaurantName(clientInput.getRestaurantName());
        order.setFoodSubtotal(clientInput.getFoodSubtotal());
        order.setDeliveryDistance(clientInput.getDeliveryDistance());
        order.setTipAmount(clientInput.getTipAmount());

        Gson gson = new Gson();
        String json = gson.toJson(order);
        ApiResult result = FoodDeliveryApiClient.add(json);

        List<FoodDeliveryOrder> orders = new ArrayList<>();
        if (result.getStatus() == 201) {
            orders.add(gson.fromJson(result.getBody(), FoodDeliveryOrder.class));
        }

        return showResult(model, clientInput,
                "POST " + FoodDeliveryApiClient.getOrdersUrl() + "   body: " + json, result, orders);
    }

    /**
     * Call DELETE /orders/{id} (secured). If "Send a valid token" is ticked,
     * get a token from the OAuth service first and send it.
     *
     * @since 20261207
     * @author Harry Abraham
     */
    @RequestMapping("/orders/delete")
    public String delete(Model model, @ModelAttribute("clientInput") ApiClientOrderInput clientInput) {

        if (clientInput.getOrderId() == null) {
            model.addAttribute("message", "Please enter an Order ID.");
            return showResult(model, clientInput, null, null, new ArrayList<FoodDeliveryOrder>());
        }

        String token = null;
        String tokenText = "no token";
        if (clientInput.isSendToken()) {
            token = FoodDeliveryApiClient.getToken();
            tokenText = (token == null) ? "token could not be obtained" : "with token";
        }

        ApiResult result = FoodDeliveryApiClient.delete(clientInput.getOrderId(), token);

        return showResult(model, clientInput,
                "DELETE " + FoodDeliveryApiClient.getOrdersUrl() + "/" + clientInput.getOrderId() + " (" + tokenText + ")",
                result, new ArrayList<FoodDeliveryOrder>());
    }

    /**
     * Send the user to the GraphQL client page.
     *
     * @since 20261207
     * @author Harry Abraham
     */
    @RequestMapping("/graphql")
    public String graphql(Model model) {
        return "callapi/graphql";
    }

    /**
     * Put everything the page needs into the model.
     */
    private String showResult(Model model, ApiClientOrderInput clientInput, String request,
            ApiResult result, List<FoodDeliveryOrder> orders) {
        model.addAttribute("clientInput", clientInput);
        model.addAttribute("ordersUrl", FoodDeliveryApiClient.getOrdersUrl());
        model.addAttribute("request", request);
        model.addAttribute("result", result);
        model.addAttribute("orders", orders);
        return VIEW;
    }
}
