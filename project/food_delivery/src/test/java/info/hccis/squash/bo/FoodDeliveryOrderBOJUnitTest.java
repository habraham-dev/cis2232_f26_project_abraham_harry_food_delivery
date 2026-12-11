package info.hccis.squash.bo;

import info.hccis.squash.jpa.entity.FoodDeliveryOrder;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the food delivery business logic (the cost calculations).
 * Based on the class example SkillsAssessmentBOJUnitTest.
 *
 * Uses the example from the project README:
 * subtotal $25.00, distance 4 km, tip $3.00
 * Delivery Fee = 4 x $1.50 = $6.00
 * Total Cost = $25.00 + $6.00 + $3.00 = $34.00
 *
 * @author Harry Abraham
 * @since 20261207
 * Issue#7
 */
public class FoodDeliveryOrderBOJUnitTest {

    /**
     * Unit test 1: 4 km should give a $6.00 delivery fee.
     */
    @Test
    public void testCalculateDeliveryFee_4km() {
        FoodDeliveryOrderBO foodDeliveryOrderBO = new FoodDeliveryOrderBO();
        double deliveryFee = foodDeliveryOrderBO.calculateDeliveryFee(4);
        Assertions.assertEquals(6.0, deliveryFee, 0.001);
    }

    /**
     * Unit test 2: processCost should fill in the delivery fee and a total of
     * $34.00 for the README example.
     */
    @Test
    public void testProcessCost_readmeExample() {
        FoodDeliveryOrder order = new FoodDeliveryOrder();
        order.setFoodSubtotal(25.0);
        order.setDeliveryDistance(4.0);
        order.setTipAmount(3.0);

        FoodDeliveryOrderBO foodDeliveryOrderBO = new FoodDeliveryOrderBO();
        foodDeliveryOrderBO.processCost(order);

        Assertions.assertEquals(6.0, order.getDeliveryFee(), 0.001);
        Assertions.assertEquals(34.0, order.getTotalCost(), 0.001);
    }
}
