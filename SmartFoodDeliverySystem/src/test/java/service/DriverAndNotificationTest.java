package service;

import domain.Driver;
import domain.Order;
import domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class DriverAndNotificationTest {

    private OrderService orderService;
    private NotificationService mockNotificationService;
    private User customer;

    @BeforeEach
    void setUp() {
        mockNotificationService = Mockito.mock(NotificationService.class);
        orderService = new OrderService(mockNotificationService);
        customer = new User("janaa", "password123", "CUSTOMER");
    }

    @Test
    void testAssignNearestDriverSuccessfully() {
        Order order = orderService.createOrder(customer);
        order.setDeliveryLocation(10.0, 10.0);

        Driver d1 = new Driver(1, "Sami", 12.0, 10.0); 
        Driver d2 = new Driver(2, "Ahmad", 20.0, 20.0); 
        orderService.addDriver(d1);
        orderService.addDriver(d2);

        orderService.setDriverSelectionStrategy(new NearestDriverStrategy());
        boolean assigned = orderService.assignDriverToOrder(order.getOrderId());

        assertTrue(assigned);
        assertEquals("PENDING", order.getStatus());
        assertEquals(d1, order.getAssignedDriver());
        assertFalse(d1.isAvailable());  

        verify(mockNotificationService, times(1)).sendNotification(
            eq("janaa"),
            contains("Sami")
        );
    }

    @Test
    void testAssignDriverFailsWhenNoDriversAvailable() {
        Order order = orderService.createOrder(customer);
        order.setDeliveryLocation(5.0, 5.0);

        Driver d1 = new Driver(1, "Sami", 0.0, 0.0);
        d1.setAvailable(false);  
        orderService.addDriver(d1);

        orderService.setDriverSelectionStrategy(new NearestDriverStrategy());
        boolean assigned = orderService.assignDriverToOrder(order.getOrderId());

        assertFalse(assigned);
        assertEquals("PENDING", order.getStatus());
        assertNull(order.getAssignedDriver());

        verify(mockNotificationService, never()).sendNotification(anyString(), anyString());
    }

    @Test
    void testUpdateOrderStatusSendsNotification() {
        Order order = orderService.createOrder(customer);

        orderService.updateOrderStatus(order.getOrderId(), "CONFIRMED");

        assertEquals("CONFIRMED", order.getStatus());

        verify(mockNotificationService, times(1)).sendNotification(
            eq("janaa"),
            contains("CONFIRMED")
        );
    }

    @Test
    void testNoNotificationForInvalidStatusTransition() {
        Order order = orderService.createOrder(customer);

        orderService.updateOrderStatus(order.getOrderId(), "DELIVERED");

        assertEquals("PENDING", order.getStatus());

        verify(mockNotificationService, never())
            .sendNotification(anyString(), anyString());
    }

    @Test
    void testOutForDeliveryNotification() {
        Order order = orderService.createOrder(customer);

        orderService.updateOrderStatus(order.getOrderId(), "CONFIRMED");
        orderService.updateOrderStatus(order.getOrderId(), "PREPARING");
        orderService.updateOrderStatus(order.getOrderId(), "READY");
        orderService.updateOrderStatus(order.getOrderId(), "OUT_FOR_DELIVERY");

        assertEquals("OUT_FOR_DELIVERY", order.getStatus());

        verify(mockNotificationService).sendNotification(
            eq("janaa"),
            contains("out for delivery")
        );
    }

    @Test
    void testDeliveredNotification() {
        Order order = orderService.createOrder(customer);

        orderService.updateOrderStatus(order.getOrderId(), "CONFIRMED");
        orderService.updateOrderStatus(order.getOrderId(), "PREPARING");
        orderService.updateOrderStatus(order.getOrderId(), "READY");
        orderService.updateOrderStatus(order.getOrderId(), "OUT_FOR_DELIVERY");
        orderService.updateOrderStatus(order.getOrderId(), "DELIVERED");

        assertEquals("DELIVERED", order.getStatus());

        verify(mockNotificationService).sendNotification(
            eq("janaa"),
            contains("delivered")
        );
    }

    @Test
    void testFastestDriverStrategy() {
        Order order = orderService.createOrder(customer);
        order.setDeliveryLocation(0.0, 0.0);

        Driver slow = new Driver(1, "Sami", 1.0, 1.0, 30.0);
        Driver fast = new Driver(2, "Ahmad", 5.0, 5.0, 80.0);
        Driver unavailable = new Driver(3, "Omar", 2.0, 2.0, 100.0);

        unavailable.setAvailable(false);

        orderService.addDriver(slow);
        orderService.addDriver(fast);
        orderService.addDriver(unavailable);

        orderService.setDriverSelectionStrategy(new FastestDriverStrategy());
        boolean assigned = orderService.assignDriverToOrder(order.getOrderId());

        assertTrue(assigned);
        assertEquals(slow, order.getAssignedDriver());
    }
}