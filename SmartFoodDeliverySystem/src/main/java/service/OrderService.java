package service;

import domain.Driver;
import domain.Order;
import domain.User;
import java.util.ArrayList;
import java.util.List;

public class OrderService {
    private List<Order> orders;
    private List<Driver> availableDrivers;
    private NotificationService notificationService;

    public OrderService() {
        this.orders = new ArrayList<>();
        this.availableDrivers = new ArrayList<>();
    }

    public OrderService(NotificationService notificationService) {
        this.orders = new ArrayList<>();
        this.availableDrivers = new ArrayList<>();
        this.notificationService = notificationService;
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

    public boolean cancelOrder(int orderId) {
        Order order = findOrderById(orderId);
        if (order != null) {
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
            if (o.getCustomer().getUsername().equals(customer.getUsername())) {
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

        if (updated && notificationService != null
                && order.getCustomer() != null) {
            notificationService.sendNotification(
                order.getCustomer().getUsername(),
                "Your order #" + order.getOrderId()
                    + " status updated to: " + newStatus
            );
        }
    }
}

}