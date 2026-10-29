package service;

import domain.Order;
import domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class OrderNotificationObserverTest {

    private NotificationService notificationServiceMock;
    private OrderService orderService;
    private User customer;

    @BeforeEach
    public void setUp() {
        notificationServiceMock = mock(NotificationService.class);
        orderService = new OrderService(notificationServiceMock);
        
        customer = new User("ali", "123456", "CUSTOMER");
    }

    @Test
    public void testValidStatusTransition() {
        Order order = orderService.createOrder("STANDARD", customer, null);
        
        orderService.updateOrderStatus(order.getOrderId(), "CONFIRMED");

        verify(notificationServiceMock).sendNotification(eq("ali"), contains("CONFIRMED"));
    }

    @Test
    public void testInvalidStatusTransition() {
        orderService.updateOrderStatus(9999, "CONFIRMED");

        verify(notificationServiceMock, never()).sendNotification(any(), any());
    }

    @Test
    public void testInvalidTransitionSendsNoNotification() {
        Order order = orderService.createOrder("STANDARD", customer, null);

        boolean result = orderService.updateOrderStatus(order.getOrderId(), "DELIVERED");

        assertFalse(result);
        verify(notificationServiceMock, never()).sendNotification(any(), any());
    }
    
    @Test
    public void testOutForDeliverySendsTwoNotifications() {
        Order order = orderService.createOrder("STANDARD", customer, null);
        int id = order.getOrderId();

        orderService.updateOrderStatus(id, "CONFIRMED");
        orderService.updateOrderStatus(id, "PREPARING");
        orderService.updateOrderStatus(id, "READY");
        clearInvocations(notificationServiceMock);

        orderService.updateOrderStatus(id, "OUT_FOR_DELIVERY");

        verify(notificationServiceMock, times(2)).sendNotification(eq("ali"), anyString());
        verify(notificationServiceMock).sendNotification(eq("ali"), contains("is out for delivery"));
    }
}