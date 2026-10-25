package service;

import domain.Driver;
import domain.Order;
import domain.User;
import domain.MenuItem;
import java.util.ArrayList;
import java.util.List;

public class OrderService {
    private List<Order> orders;
    private List<Driver> availableDrivers;
    private NotificationService notificationService;
    private DeliveryPolicy deliveryPolicy;
    private double minimumOrderValue = 10.0;

    public OrderService() {
        this.orders = new ArrayList<>();
        this.availableDrivers = new ArrayList<>();
        this.deliveryPolicy = new StandardDeliveryPolicy();
    }

    public OrderService(NotificationService notificationService) {
        this.orders = new ArrayList<>();
        this.availableDrivers = new ArrayList<>();
        this.notificationService = notificationService;
        this.deliveryPolicy = new StandardDeliveryPolicy();
    }

    public void setDeliveryPolicy(DeliveryPolicy deliveryPolicy) {
        this.deliveryPolicy = deliveryPolicy;
    }

    public DeliveryPolicy getDeliveryPolicy() {
        return deliveryPolicy;
    }

    public void setMinimumOrderValue(double minimumOrderValue) {
        this.minimumOrderValue = minimumOrderValue;
    }

    public void setNotificationService(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public void addDriver(Driver driver) {
        if (driver != null) {
            availableDrivers.add(driver);
        }
    }

    public List<Driver> getAvailableDrivers() {
        return availableDrivers;
    }

    public Order createOrder(User customer) {
        Order newOrder = new Order(customer);
        orders.add(newOrder);
        return newOrder;
    }

    // US2.1, US2.2 & US2.3: Place Order validation and delivery policy enforcement
    public boolean placeOrder(Order order) {
        if (order == null || order.getCustomer() == null) {
            return false;
        }

        // US2.2: Reject empty orders
        if (order.getItems() == null || order.getItems().isEmpty()) {
            return false;
        }

        // US2.2: Reject unavailable items or invalid prices
        for (MenuItem item : order.getItems()) {
            if (item == null || !item.isAvailable() || item.getPrice() < 0) {
                return false;
            }
        }

        // US2.3: Reject orders below minimum order value
        if (order.getTotalPrice() < minimumOrderValue) {
            return false;
        }

        // Apply Delivery Policy (Strategy Pattern)
        if (deliveryPolicy != null) {
            double fee = deliveryPolicy.calculateDeliveryFee(order);
            order.setDeliveryFee(fee);
        }

        return true;
    }

    // US2.4: Cancel order rules
    public boolean cancelOrder(int orderId) {
        Order order = findOrderById(orderId);
        if (order != null) {
            // Reject cancellation if the order entered preparation or beyond
            if ("PREPARING".equals(order.getStatus()) || "IN_TRANSIT".equals(order.getStatus()) || "DELIVERED".equals(order.getStatus())) {
                return false;
            }
            return order.cancelOrder();
        }
        System.out.println("Order with ID " + orderId + " not found.");
        return false;
    }

    public Order findOrderById(int orderId) {
        for (Order o : orders) {
            if (o.getOrderId() == orderId) {
                return o;
            }
        }
        return null;
    }

    public List<Order> getOrdersByCustomer(User customer) {
        List<Order> customerOrders = new ArrayList<>();
        for (Order o : orders) {
            if (o.getCustomer() != null && customer != null && 
                o.getCustomer().getUsername().equals(customer.getUsername())) {
                customerOrders.add(o);
            }
        }
        return customerOrders;
    }

    public List<Order> getAllOrders() {
        return orders;
    }

    public boolean assignDriverToOrder(Order order, DriverSelectionStrategy strategy) {
        if (order == null || strategy == null || !"PENDING".equals(order.getStatus())) {
            return false;
        }

        Driver selectedDriver = strategy.selectDriver(
            availableDrivers, order.getDeliveryX(), order.getDeliveryY()
        );

        if (selectedDriver != null && selectedDriver.isAvailable()) {
            selectedDriver.setAvailable(false);
            order.setAssignedDriver(selectedDriver);

            if (notificationService != null && order.getCustomer() != null) {
                notificationService.sendNotification(
                    order.getCustomer().getUsername(),
                    "Driver " + selectedDriver.getName()
                        + " has been assigned to your order #" + order.getOrderId()
                );
            }

            return true;
        }

        return false;
    }

    public void updateOrderStatus(Order order, String newStatus) {
        if (order != null) {
            boolean updated = order.updateStatus(newStatus);

            if (updated && notificationService != null && order.getCustomer() != null) {
                notificationService.sendNotification(
                    order.getCustomer().getUsername(),
                    "Your order #" + order.getOrderId()
                        + " status updated to: " + newStatus
                );
            }
        }
    }
}