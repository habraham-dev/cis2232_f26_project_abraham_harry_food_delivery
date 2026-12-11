package info.hccis.squash.entity;

/**
 * Holds what the user types on the Order API Client page
 * (same idea as ReportFoodDeliveryOrder for the report page).
 *
 * @author Harry Abraham
 * @since 20261207
 * Issue#7
 */
public class ApiClientOrderInput {

    private Integer orderId;
    private String customerName;
    private String restaurantName;
    private Double foodSubtotal;
    private Double deliveryDistance;
    private Double tipAmount;
    private boolean sendToken = true;

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }

    public Double getFoodSubtotal() {
        return foodSubtotal;
    }

    public void setFoodSubtotal(Double foodSubtotal) {
        this.foodSubtotal = foodSubtotal;
    }

    public Double getDeliveryDistance() {
        return deliveryDistance;
    }

    public void setDeliveryDistance(Double deliveryDistance) {
        this.deliveryDistance = deliveryDistance;
    }

    public Double getTipAmount() {
        return tipAmount;
    }

    public void setTipAmount(Double tipAmount) {
        this.tipAmount = tipAmount;
    }

    public boolean isSendToken() {
        return sendToken;
    }

    public void setSendToken(boolean sendToken) {
        this.sendToken = sendToken;
    }
}
