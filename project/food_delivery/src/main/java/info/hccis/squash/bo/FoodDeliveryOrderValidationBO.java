package info.hccis.squash.bo;

import info.hccis.squash.jpa.entity.FoodDeliveryOrder;
import java.util.ArrayList;

/**
 * Custom business validation for food delivery orders. These are rules of the
 * business that are checked in addition to the Spring validation annotations
 * in the FoodDeliveryOrder class. Based on the class example
 * SkillsAssessmentValidationBO.
 *
 * @author Harry Abraham
 * @since 20261210
 * Issue#8
 */
public class FoodDeliveryOrderValidationBO {

    /**
     * Check an order against the business rules. A value that was left empty is
     * skipped here because the Spring validation already reports it.
     *
     * @param foodDeliveryOrder the order entered by the user
     * @return list of error messages (empty if the order follows all the rules)
     * @since 20261210
     * @author Harry Abraham
     */
    public ArrayList<String> validate(FoodDeliveryOrder foodDeliveryOrder) {

        ArrayList<String> errors = new ArrayList<>();

        Double foodSubtotal = foodDeliveryOrder.getFoodSubtotal();
        Double deliveryDistance = foodDeliveryOrder.getDeliveryDistance();
        Double tipAmount = foodDeliveryOrder.getTipAmount();

        //An order has to contain some food.
        if (foodSubtotal != null && foodSubtotal <= 0) {
            errors.add("Food subtotal must be more than $0.00");
        }

        if (deliveryDistance != null && deliveryDistance < 0) {
            errors.add("Delivery distance can not be negative");
        }

        if (tipAmount != null && tipAmount < 0) {
            errors.add("Tip amount can not be negative");
        }

        //Catches typing mistakes such as a tip of 300 instead of 3.00.
        if (foodSubtotal != null && foodSubtotal > 0
                && tipAmount != null && tipAmount > foodSubtotal) {
            errors.add("Tip amount can not be more than the food subtotal");
        }

        return errors;
    }
}
