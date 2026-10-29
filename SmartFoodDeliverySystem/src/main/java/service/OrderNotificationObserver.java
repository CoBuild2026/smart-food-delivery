package service;

import domain.Order;
import java.util.Observable;
import java.util.Observer;
@SuppressWarnings("deprecation")

public class OrderNotificationObserver implements Observer {

    private NotificationService notificationService;

    public OrderNotificationObserver(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Override
    public void update(Observable o, Object arg) {
        if (arg instanceof Order) {
            Order order = (Order) arg;
            if (order.getCustomer() == null) {
                return;
            }
            String username = order.getCustomer().getContactAddress();
            String status = order.getStatus();
            
            notificationService.sendNotification(username, "Order #" + order.getOrderId() + " status changed to: " + status);
            
            if ("OUT_FOR_DELIVERY".equals(status)) {
                notificationService.sendNotification(username, "Your order #" + order.getOrderId() + " is out for delivery!");
            } else if ("DELIVERED".equals(status)) {
                notificationService.sendNotification(username, "Your order #" + order.getOrderId() + " has been delivered!");
            }
        }
    }
}