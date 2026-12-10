package service;

import domain.Driver;
import domain.ExpressOrder;
import domain.MenuItem;
import domain.Order;
import domain.ScheduledOrder;
import domain.StandardOrder;
import domain.User;
import repository.InMemoryOrderRepository;
import repository.OrderRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Observable;

@SuppressWarnings("deprecation")
public class OrderService extends Observable {
    private List<Driver> drivers = new ArrayList<>();
    private NotificationService notificationService;
    private DeliveryPolicy deliveryPolicy;
    private DriverSelectionStrategy driverSelectionStrategy;
    private double minimumOrderValue = 0.0;
    private double maxDeliveryRadiusKm = Double.POSITIVE_INFINITY;
    private DateTimeService dateTimeService;
    private OrderRepository orderRepository;

    public OrderService(NotificationService notificationService) {
        this(notificationService, new SystemDateTimeService());
    }

    public OrderService(NotificationService notificationService, DateTimeService dateTimeService) {
        this(notificationService, dateTimeService, new InMemoryOrderRepository());
    }

    public OrderService(NotificationService notificationService,
                        DateTimeService dateTimeService,
                        OrderRepository orderRepository) {
        this.notificationService = notificationService;
        this.dateTimeService = dateTimeService;
        this.orderRepository = orderRepository;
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

    /**
     * Sets the delivery zone as a maximum straight-line distance between the
     * restaurant and the customer. Orders beyond it are rejected.
     *
     * @param maxDeliveryRadiusKm the maximum delivery radius in km
     */
    public void setMaxDeliveryRadius(double maxDeliveryRadiusKm) {
        this.maxDeliveryRadiusKm = maxDeliveryRadiusKm;
    }
    /**
     * Returns a copy of the registered drivers.
     *
     * @return the drivers
     */
    public List<Driver> getDrivers() {
        return new ArrayList<>(drivers);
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
        orderRepository.save(order);
        return order;
    }

    public Order getOrder(int orderId) {
        return orderRepository.findById(orderId).orElse(null);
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
        if (order.hasInvalidQuantity() || !order.hasValidDeliveryAddress()) {
            return false;
        }
        if (order.getRestaurantToCustomerDistance() > maxDeliveryRadiusKm) {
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

        orderRepository.save(order);
        return true;
    }
    /**
     * Applies a pricing strategy to the order: final total = strategy price
     * + delivery fee + type-specific extra fee.
     *
     * @param order    the order to price
     * @param strategy the pricing strategy to use
     * @return the final total that was set on the order
     */
    public double applyPricing(Order order, PricingStrategy strategy) {
        double finalTotal = strategy.calculateFinalPrice(order)
                + order.getDeliveryFee() + order.calculateExtraFee();
        order.setFinalTotal(finalTotal);
        return finalTotal;
    }
    public boolean cancelOrder(int orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            return false;
        }
        boolean cancelled = order.cancelOrder();
        if (cancelled) {
            orderRepository.save(order);
        }
        return cancelled;
    }

    public boolean assignDriverToOrder(int orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null || driverSelectionStrategy == null) {
            return false;
        }

        List<Driver> availableDrivers = new ArrayList<>();
        for (Driver d : drivers) {
            if (d.isAvailable()) {
                availableDrivers.add(d);
            }
        }

        // قراءة المسافة والوزن الحقيقيين من كائن الطلب
        double distanceKm = order.getDeliveryDistance();
        double orderWeightKg = order.getOrderWeightKg();

        Driver selectedDriver = driverSelectionStrategy.selectDriver(
                availableDrivers, distanceKm, orderWeightKg, order.getDeliveryX(), order.getDeliveryY());
        if (selectedDriver == null) {
            return false;
        }

        selectedDriver.setAvailable(false);
        order.setAssignedDriver(selectedDriver);
        orderRepository.save(order);

        if (notificationService != null && order.getCustomer() != null) {
            notificationService.sendNotification(
                order.getCustomer().getContactAddress(),
                "Driver " + selectedDriver.getName() + " has been assigned to your order #" + order.getOrderId()
            );
        }
        String driverContact = selectedDriver.getContactAddress();
        if (notificationService != null && driverContact != null && !driverContact.isEmpty()) {
            notificationService.sendNotification(driverContact,
                "You have been assigned order #" + order.getOrderId());
        }
        return true;
    }

    public boolean updateOrderStatus(int orderId, String newStatus) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            return false;
        }

        boolean updated = order.updateStatus(newStatus);
        if (updated) {
            orderRepository.save(order);
            setChanged();
            notifyObservers(order);
        }

        return updated;
    }
}