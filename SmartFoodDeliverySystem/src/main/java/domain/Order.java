package domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
/**
 * Represents an Order entity in the Smart Food Delivery System (Version 1.3).
 * Updated to support dynamic delivery distance and order weight calculations.
 * 
 * @author jana (Version 1.3)
 * @version 1.3
 */

public abstract class Order {
    private static int idCounter = 1;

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

    protected Order(User customer) {
        this.orderId = idCounter++;
        this.customer = customer;
        this.items = new ArrayList<>();
        this.status = "PENDING";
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

    public void addItem(MenuItem item) {
        if ("CANCELLED".equals(this.status) || "DELIVERED".equals(this.status)) {
            return;
        }
        // فحص سلامة الوجبة: يمنع الوجبات الـ null أو التي سعرها أقل من صفر
        if (item == null || item.getPrice() < 0) {
            return; 
        }
        
        // فحص إذا كان العنصر موجوداً مسبقاً في القائمة لتفادي التكرار
        for (MenuItem existingItem : items) {
            if (existingItem.getName() != null && existingItem.getName().equalsIgnoreCase(item.getName())) {
                calculateTotal();
                return;
            }
        }

        this.items.add(item);
        calculateTotal();
    }

    public void removeItem(MenuItem item) {
        if ("CANCELLED".equals(this.status) || "DELIVERED".equals(this.status)) {
            return;
        }
        this.items.remove(item);
        calculateTotal();
    }

    public void calculateTotal() {
        double sum = 0;
        for (MenuItem item : items) {
            sum += item.getPrice();
        }
        this.totalPrice = sum;
    }

    /**
     * Cancels the order only while it is pending.
     *
     * @return true if the order is cancelled, otherwise false
     */
    public boolean cancelOrder() {
        if (!"PENDING".equals(this.status)) {
            System.out.println("Only pending orders can be cancelled.");
            return false;
        }

        this.status = "CANCELLED";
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
     * @param status the new order status
     * @return true if the status was updated, otherwise false
     */
    public boolean setStatus(String status) {
        return updateStatus(status);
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
     * @author jana (Version 1.3)
     */
    public double getDeliveryDistance() {
        return deliveryDistance;
    }

    /**
     * Gets the total delivery distance in kilometers.
     * 
     * @return delivery distance in km
     * @author jana (Version 1.3)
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
     * @author jana (Version 1.3)
     */
    public void setFinalTotal(double finalTotal) {
        this.finalTotal = finalTotal;
    }

    /**
     * Gets the order weight in kilograms.
     * 
     * @return order weight in kg
     * @author jana (Version 1.3)
     */
    public double getOrderWeightKg() {
        return orderWeightKg;
    }

    /**
     * Sets the order weight in kilograms for EV driver dynamic calculations.
     * 
     * @param orderWeightKg order weight in kg
     * @author jana (Version 1.3)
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

    public String getDeliveryAddress() {
        return "X: " + deliveryX + ", Y: " + deliveryY;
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
    
    private boolean isPaid = false;

    public boolean isPaid() {
        return isPaid;
    }

    public void setPaid(boolean paid) {
        isPaid = paid;
    }

    public boolean updateStatus(String newStatus) {
        if ("DELIVERED".equals(this.status) || "CANCELLED".equals(this.status)) {
            System.out.println("Cannot change status of a completed/cancelled order.");
            return false;
        }

        if ("PENDING".equals(this.status) && "CONFIRMED".equals(newStatus)) {
            this.status = newStatus;
            return true;
        } else if ("CONFIRMED".equals(this.status) && "PREPARING".equals(newStatus)) {
            this.status = newStatus;
            return true;
        } else if ("PREPARING".equals(this.status) && "READY".equals(newStatus)) {
            this.status = newStatus;
            return true;
        } else if ("READY".equals(this.status) && "OUT_FOR_DELIVERY".equals(newStatus)) {
            this.status = newStatus;
            return true;
        } else if ("OUT_FOR_DELIVERY".equals(this.status) && "DELIVERED".equals(newStatus)) {
            this.status = newStatus;
            return true;
        }

        System.out.println("Invalid status transition from " + this.status + " to " + newStatus);
        return false;
    }
}