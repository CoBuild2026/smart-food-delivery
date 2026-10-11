package domain;

import java.util.ArrayList;
import java.util.List;

public class Order {
    private static int idCounter = 1;

    private int orderId;
    private User customer;
    private List<MenuItem> items;
    private String status; // PENDING, CONFIRMED, ASSIGNED, OUT_FOR_DELIVERY, DELIVERED, CANCELLED
    private double totalPrice;

    private Driver assignedDriver;
    private double deliveryX;
    private double deliveryY;

    public Order(User customer) {
        this.orderId = idCounter++;
        this.customer = customer;
        this.items = new ArrayList<>();
        this.status = "PENDING";
        this.totalPrice = 0.0;
    }

    public void addItem(MenuItem item) {
        if ("CANCELLED".equals(this.status)) {
            System.out.println("Cannot add items to a cancelled order.");
            return;
        }
        this.items.add(item);
        calculateTotal();
    }

    public void removeItem(MenuItem item) {
        if ("CANCELLED".equals(this.status)) {
            System.out.println("Cannot remove items from a cancelled order.");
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

    public boolean cancelOrder() {
        if ("DELIVERED".equals(this.status)) {
            System.out.println("Order already delivered and cannot be cancelled.");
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

    public void setStatus(String status) {
        this.status = status;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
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

    @Override
    public String toString() {
        return "Order #" + orderId + " | Customer: " + customer.getUsername() +
               " | Items Count: " + items.size() + " | Total: $" + totalPrice +
               " | Status: " + status;
    }
}