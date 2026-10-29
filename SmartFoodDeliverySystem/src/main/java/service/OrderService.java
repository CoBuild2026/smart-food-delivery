package service;

import domain.Driver;
import domain.MenuItem;
import domain.Order;
import domain.StandardOrder;
import domain.ExpressOrder;
import domain.ScheduledOrder;
import domain.User;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Observable;

@SuppressWarnings("deprecation")
public class OrderService extends Observable {
    private Map<Integer, Order> orders = new HashMap<>();
    private List<Driver> drivers = new ArrayList<>();
    private NotificationService notificationService;
    private DeliveryPolicy deliveryPolicy;
    private DriverSelectionStrategy driverSelectionStrategy;
    private double minimumOrderValue = 0.0;
    private DateTimeService dateTimeService;

    public OrderService(NotificationService notificationService) {
        this(notificationService, new SystemDateTimeService());
    }

    public OrderService(NotificationService notificationService, DateTimeService dateTimeService) {
        this.notificationService = notificationService;
        this.dateTimeService = dateTimeService;
        if (notificationService != null) {
            this.addObserver(new OrderNotificationObserver(notificationService));
        }
    }

    public void setDeliveryPolicy(DeliveryPolicy deliveryPolicy) {
        this.deliveryPolicy = deliveryPolicy;
    }

    public void setDriverSelectionStrategy(DriverSelectionStrategy strategy) {
        this.driverSelectionStrategy = strategy;
    }

    public void setMinimumOrderValue(double minimumOrderValue) {
        this.minimumOrderValue = minimumOrderValue;
    }

    public void addDriver(Driver driver) {
        this.drivers.add(driver);
    }

    public Order createOrder(User customer) {
        return createOrder("STANDARD", customer, null);
    }

    public Order createOrder(String type, User customer, LocalDateTime scheduledTime) {
        Order order;
        switch (type) {
            case "EXPRESS":
                order = new ExpressOrder(customer);
                break;
            case "SCHEDULED":
                order = new ScheduledOrder(customer, scheduledTime);
                break;
            default:
                order = new StandardOrder(customer);
        }
        orders.put(order.getOrderId(), order);
        return order;
    }

    public Order getOrder(int orderId) {
        return orders.get(orderId);
    }

    public boolean placeOrder(Order order) {
        if (order == null || order.getItems().isEmpty()) {
            return false;
        }
        try {
            order.validate(dateTimeService.now());
        } catch (IllegalArgumentException e) {
            return false;
        }
        for (MenuItem item : order.getItems()) {
            if (item == null || !item.isAvailable() || item.getPrice() < 0) {
                return false;
            }
        }

        if (order.getTotalPrice() < minimumOrderValue) {
            return false;
        }

        if (deliveryPolicy != null) {
            double fee = deliveryPolicy.calculateDeliveryFee(order);
            order.setDeliveryFee(fee);
        }

        return true;
    }

    public boolean cancelOrder(int orderId) {
        Order order = orders.get(orderId);
        if (order == null) {
            return false;
        }
        return order.cancelOrder();
    }

    public boolean assignDriverToOrder(int orderId) {
        Order order = orders.get(orderId);
        if (order == null || driverSelectionStrategy == null) {
            return false;
        }

        List<Driver> availableDrivers = new ArrayList<>();
        for (Driver d : drivers) {
            if (d.isAvailable()) {
                availableDrivers.add(d);
            }
        }

        double distanceKm = 3.0; 
        double orderWeightKg = 2.0; 

        Driver selectedDriver = driverSelectionStrategy.selectDriver(availableDrivers, distanceKm, orderWeightKg);
        if (selectedDriver == null) {
            return false;
        }

        selectedDriver.setAvailable(false);
        order.setAssignedDriver(selectedDriver);

        if (notificationService != null && order.getCustomer() != null) {
            notificationService.sendNotification(
            		order.getCustomer().getContactAddress(),
                "Driver " + selectedDriver.getName() + " has been assigned to your order #" + order.getOrderId()
            );
        }

        return true;
    }

    public boolean updateOrderStatus(int orderId, String newStatus) {
        Order order = orders.get(orderId);
        if (order == null) {
            return false;
        }

        boolean updated = order.updateStatus(newStatus);
        if (updated) {
            setChanged();
            notifyObservers(order);
        }

        return updated;
    }
}