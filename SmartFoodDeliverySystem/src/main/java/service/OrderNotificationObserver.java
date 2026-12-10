package service;

import domain.Order;
import java.util.Observable;
import java.util.Observer;

/**
 * Observer that notifies the customer, the restaurant and the assigned driver
 * whenever an order changes status.
 */
@SuppressWarnings("deprecation")
public class OrderNotificationObserver implements Observer {

    private NotificationService notificationService;

    public OrderNotificationObserver(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Override
    public void update(Observable o, Object arg) {
        if (!(arg instanceof Order)) {
            return;
        }
        Order order = (Order) arg;
        String status = order.getStatus();
        int id = order.getOrderId();

        notifyCustomer(order, status, id);
        send(order.getRestaurantContact(), "Order #" + id + " status changed to: " + status);
        notifyDriver(order, status, id);
    }

    private void notifyCustomer(Order order, String status, int id) {
        if (order.getCustomer() == null) {
            return;
        }
        String customer = order.getCustomer().getContactAddress();
        send(customer, "Order #" + id + " status changed to: " + status);

        if ("OUT_FOR_DELIVERY".equals(status)) {
            send(customer, "Your order #" + id + " is out for delivery!");
        } else if ("DELIVERED".equals(status)) {
            send(customer, "Your order #" + id + " has been delivered!");
        }
    }

    private void notifyDriver(Order order, String status, int id) {
        if (order.getAssignedDriver() == null) {
            return;
        }
        if ("READY".equals(status)) {
            send(order.getAssignedDriver().getContactAddress(), "Order #" + id + " is ready for pickup.");
        } else if ("DELIVERED".equals(status)) {
            send(order.getAssignedDriver().getContactAddress(), "Order #" + id + " delivery completed. Thank you!");
        }
    }

    private void send(String recipient, String message) {
        if (recipient != null && !recipient.isEmpty()) {
            notificationService.sendNotification(recipient, message);
        }
    }
}