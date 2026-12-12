package domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Represents an Order entity in the Smart Food Delivery System (Version 1.4).
 * Updated to support dynamic delivery distance and order weight calculations.
 * 
 * @author sujood
 * @version 1.4
 */
public abstract class Order {

    private static final Logger LOGGER = Logger.getLogger(Order.class.getName());

    private static int idCounter = 1;

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_CANCELLED = "CANCELLED";
    private static final String STATUS_DELIVERED = "DELIVERED";

    private int orderId;
    private User customer;
    private List<MenuItem> items;
    private String status; // PENDING, CONFIRMED, ASSIGNED, OUT_FOR_DELIVERY, DELIVERED, CANCELLED
    private double totalPrice;
    private double deliveryDistance;
    private double deliveryFee;
    private double finalTotal;
    private double orderWeightKg = 1.0; // وزن افتراضي للطلب

    private Driver assignedDriver;
    private double deliveryX;
    private double deliveryY;
    private double restaurantX;
    private double restaurantY;
    private String addressText;
    private String restaurantContact;
    private final Map<MenuItem, Integer> quantities = new IdentityHashMap<>();
    private boolean invalidQuantity = false;
    private boolean isPaid = false;

    protected Order(User customer) {
        this.orderId = idCounter++;
        this.customer = customer;
        this.items = new ArrayList<>();
        this.status = STATUS_PENDING;
        this.totalPrice = 0.0;
    }

    /**
     * Returns the order type name (STANDARD, EXPRESS, SCHEDULED).
     *
     * @return the order type
     */
    public abstract String getOrderType();

    /**
     * Extra fee specific to the order type. Default is no extra fee.
     *
     * @return the extra fee
     */
    public double calculateExtraFee() {
        return 0.0;
    }

    /**
     * Type-specific validation. Default is nothing extra to check.
     *
     * @param now the current date/time (passed in so it can be mocked in tests)
     */
    public void validate(LocalDateTime now) {
    }

    /**
     * Adds one unit of the given item to the order.
     *
     * @param item the menu item to add
     */
    public void addItem(MenuItem item) {
        addItem(item, 1);
    }

    /**
     * Checks whether the order is cancelled or delivered.
     *
     * @return true if the order is closed
     */
    private boolean isOrderClosed() {
        return STATUS_CANCELLED.equals(status) || STATUS_DELIVERED.equals(status);
    }

    /**
     * Adds the given quantity of an item to the order. If the item is already
     * in the order its quantity is increased. A quantity below 1 marks the
     * order as having an invalid quantity, so it is rejected when placed.
     *
     * @param item     the menu item to add
     * @param quantity how many units to add (must be at least 1)
     */
    public void addItem(MenuItem item, int quantity) {
        if (isOrderClosed()) {
            return;
        }

        if (item == null || item.getPrice() < 0) {
            return;
        }

        if (quantity < 1) {
            this.invalidQuantity = true;
            return;
        }

        for (MenuItem existingItem : items) {
            if (existingItem.getName() != null
                    && existingItem.getName().equalsIgnoreCase(item.getName())) {
                quantities.merge(existingItem, quantity, Integer::sum);
                calculateTotal();
                return;
            }
        }

        this.items.add(item);
        this.quantities.put(item, quantity);
        calculateTotal();
    }

    /**
     * Returns the quantity ordered of the given item.
     *
     * @param item the menu item
     * @return the quantity, or 0 if the item is not in the order
     */
    public int getQuantity(MenuItem item) {
        return quantities.getOrDefault(item, 0);
    }

    /**
     * Tells whether an invalid (below 1) quantity was ever supplied.
     *
     * @return true if the order contains an invalid quantity
     */
    public boolean hasInvalidQuantity() {
        return invalidQuantity;
    }

    /**
     * Removes an item from the order and updates the total price.
     *
     * @param item the menu item to remove
     */
    public void removeItem(MenuItem item) {
        if (isOrderClosed()) {
            return;
        }

        this.items.remove(item);
        this.quantities.remove(item);
        calculateTotal();
    }

    /**
     * Calculates the total price of all items in the order.
     */
    public void calculateTotal() {
        double sum = 0;

        for (MenuItem item : items) {
            sum += item.getPrice() * quantities.getOrDefault(item, 1);
        }

        this.totalPrice = sum;
    }

    /**
     * Cancels the order only while it is pending.
     *
     * @return true if the order is cancelled, otherwise false
     */
    public boolean cancelOrder() {
        if (!STATUS_PENDING.equals(this.status)) {
            LOGGER.warning("Only pending orders can be cancelled.");
            return false;
        }

        this.status = STATUS_CANCELLED;
        return true;
    }

    public int getOrderId() {
        return orderId;
    }

    public User getCustomer() {
        return customer;
    }

    public List<MenuItem> getItems() {
        return items;
    }

    public String getStatus() {
        return status;
    }

    /**
     * Updates the order status only if the transition is valid.
     *
     * @param newStatus the new order status
     * @return true if the status was updated, otherwise false
     */
    public boolean updateStatus(String newStatus) {
        if (isOrderClosed()) {
            LOGGER.warning("Cannot change status of a completed/cancelled order.");
            return false;
        }

        if (isValidTransition(this.status, newStatus)) {
            this.status = newStatus;
            return true;
        }

        LOGGER.warning("Invalid status transition from " + this.status + " to " + newStatus);
        return false;
    }

    /**
     * Checks whether the requested status transition is valid.
     *
     * @param current the current order status
     * @param next the requested new status
     * @return true if the transition is valid
     */
    private boolean isValidTransition(String current, String next) {
        if (STATUS_PENDING.equals(current) && "CONFIRMED".equals(next)) {
            return true;
        }

        if ("CONFIRMED".equals(current) && "PREPARING".equals(next)) {
            return true;
        }

        if ("PREPARING".equals(current) && "READY".equals(next)) {
            return true;
        }

        if ("READY".equals(current) && "OUT_FOR_DELIVERY".equals(next)) {
            return true;
        }

        if ("OUT_FOR_DELIVERY".equals(current) && STATUS_DELIVERED.equals(next)) {
            return true;
        }

        return false;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    /**
     * Gets the total delivery distance in kilometers.
     *
     * @return delivery distance in km
     * @author sujood (Version 1.4)
     */
    public double getDeliveryDistance() {
        return deliveryDistance;
    }

    /**
     * Sets the total delivery distance in kilometers.
     *
     * @param deliveryDistance delivery distance in km
     * @author sujood (Version 1.4)
     */
    public void setDeliveryDistance(double deliveryDistance) {
        if (deliveryDistance >= 0) {
            this.deliveryDistance = deliveryDistance;
        }
    }

    public double getDeliveryFee() {
        return deliveryFee;
    }

    public void setDeliveryFee(double deliveryFee) {
        if (deliveryFee >= 0) {
            this.deliveryFee = deliveryFee;
        }
    }

    public double getFinalTotal() {
        if (finalTotal > 0) {
            return finalTotal;
        }

        return totalPrice + deliveryFee + calculateExtraFee();
    }

    /**
     * Sets the final calculated total for the order.
     *
     * @param finalTotal final order total amount
     * @author sujood (Version 1.4)
     */
    public void setFinalTotal(double finalTotal) {
        this.finalTotal = finalTotal;
    }

    /**
     * Gets the order weight in kilograms.
     *
     * @return order weight in kg
     * @author sujood (Version 1.4)
     */
    public double getOrderWeightKg() {
        return orderWeightKg;
    }

    /**
     * Sets the order weight in kilograms for EV driver dynamic calculations.
     *
     * @param orderWeightKg order weight in kg
     * @author sujood (Version 1.4)
     */
    public void setOrderWeightKg(double orderWeightKg) {
        if (orderWeightKg >= 0) {
            this.orderWeightKg = orderWeightKg;
        }
    }

    public Driver getAssignedDriver() {
        return assignedDriver;
    }

    public void setAssignedDriver(Driver assignedDriver) {
        this.assignedDriver = assignedDriver;
    }

    public double getDeliveryX() {
        return deliveryX;
    }

    public double getDeliveryY() {
        return deliveryY;
    }

    public void setDeliveryLocation(double x, double y) {
        this.deliveryX = x;
        this.deliveryY = y;
    }

    /**
     * Returns the delivery address: the text address when one was set,
     * otherwise the delivery coordinates.
     *
     * @return the delivery address
     */
    public String getDeliveryAddress() {
        if (addressText != null) {
            return addressText;
        }

        return "X: " + deliveryX + ", Y: " + deliveryY;
    }

    /**
     * Sets an optional text delivery address.
     *
     * @param addressText the address text
     */
    public void setDeliveryAddress(String addressText) {
        this.addressText = addressText;
    }

    /**
     * Checks the delivery address: coordinates must be finite numbers and, if a
     * text address was set, it must not be blank.
     *
     * @return true if the delivery address is valid
     */
    public boolean hasValidDeliveryAddress() {
        boolean coordsOk = Double.isFinite(deliveryX) && Double.isFinite(deliveryY);
        boolean textOk = addressText == null || !addressText.trim().isEmpty();

        return coordsOk && textOk;
    }

    /**
     * Sets the location of the restaurant preparing this order.
     *
     * @param x the restaurant x coordinate (km)
     * @param y the restaurant y coordinate (km)
     */
    public void setRestaurantLocation(double x, double y) {
        this.restaurantX = x;
        this.restaurantY = y;
    }

    /**
     * Sets the address (e.g. email) used to notify the restaurant about this order.
     *
     * @param restaurantContact the restaurant contact address, or null for none
     */
    public void setRestaurantContact(String restaurantContact) {
        this.restaurantContact = restaurantContact;
    }

    /**
     * Returns the address used to notify the restaurant.
     *
     * @return the restaurant contact address, or null if none
     */
    public String getRestaurantContact() {
        return restaurantContact;
    }

    /**
     * Returns the straight-line distance between the restaurant and the delivery location.
     *
     * @return the distance in km
     */
    public double getRestaurantToCustomerDistance() {
        return Math.hypot(deliveryX - restaurantX, deliveryY - restaurantY);
    }

    @Override
    public String toString() {
        return "Order #" + orderId
                + " | Customer: " + customer.getUsername()
                + " | Items Count: " + items.size()
                + " | Items Total: $" + totalPrice
                + " | Delivery Fee: $" + deliveryFee
                + " | Final Total: $" + getFinalTotal()
                + " | Status: " + status;
    }

    public boolean isPaid() {
        return isPaid;
    }

    public void setPaid(boolean paid) {
        isPaid = paid;
    }
}