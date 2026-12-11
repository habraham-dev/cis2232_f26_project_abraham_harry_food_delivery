package info.hccis.squash.rest;

import com.google.gson.Gson;
import info.hccis.squash.jpa.entity.FoodDeliveryOrder;
import javax.ws.rs.core.Response;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the REST service (FoodDeliveryOrderService).
 *
 * These call the service methods directly. Instead of the real database they
 * use FakeFoodDeliveryOrderRepository, a pretend database kept in memory, so
 * the tests run without MySQL.
 *
 * @author Harry Abraham
 * @since 20261207
 * Issue#7
 */
public class FoodDeliveryOrderServiceJUnitTest {

    private FakeFoodDeliveryOrderRepository fakeRepository;
    private FoodDeliveryOrderService foodDeliveryOrderService;

    /**
     * Before each test: a new empty pretend database and a new service.
     */
    @BeforeEach
    public void setUp() {
        fakeRepository = new FakeFoodDeliveryOrderRepository();
        foodDeliveryOrderService = new FoodDeliveryOrderService(fakeRepository);
    }

    /**
     * Unit test 3 (REST): POST with invalid data (no customer name, negative
     * tip) must return 400 Bad Request and must not save anything.
     */
    @Test
    public void testCreate_invalidData_returns400() {
        String json = "{\"restaurantName\":\"Pizza Delight\",\"foodSubtotal\":25.0,"
                + "\"deliveryDistance\":4.0,\"tipAmount\":-3.0}";

        Response response = foodDeliveryOrderService.create(json);

        Assertions.assertEquals(400, response.getStatus());
        Assertions.assertEquals(0, fakeRepository.count());
    }

    /**
     * Unit test 4 (REST): POST with valid data must return 201 Created, save
     * the order and send back the calculated total cost ($34.00).
     */
    @Test
    public void testCreate_validOrder_returns201WithTotalCost() {
        String json = "{\"customerName\":\"Harry\",\"restaurantName\":\"Pizza Delight\","
                + "\"foodSubtotal\":25.0,\"deliveryDistance\":4.0,\"tipAmount\":3.0}";

        Response response = foodDeliveryOrderService.create(json);

        Assertions.assertEquals(201, response.getStatus());
        Assertions.assertEquals(1, fakeRepository.count());

        FoodDeliveryOrder saved = new Gson().fromJson((String) response.getEntity(), FoodDeliveryOrder.class);
        Assertions.assertEquals(34.0, saved.getTotalCost(), 0.001);
    }
}
