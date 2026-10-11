package service;

import domain.Driver;
import domain.Order;
import domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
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

        DriverSelectionStrategy strategy = new NearestDriverStrategy();
        boolean assigned = orderService.assignDriverToOrder(order, strategy);

        assertTrue(assigned);
        assertEquals("ASSIGNED", order.getStatus());
        assertEquals(d1, order.getAssignedDriver());
        assertFalse(d1.isAvailable());  

        verify(mockNotificationService, times(1)).sendNotification(
            eq("janaa"),
            contains("Driver Sami has been assigned")
        );
    }

    @Test
    void testAssignDriverFailsWhenNoDriversAvailable() {
        Order order = orderService.createOrder(customer);
        order.setDeliveryLocation(5.0, 5.0);

        Driver d1 = new Driver(1, "Sami", 0.0, 0.0);
        d1.setAvailable(false);  
        orderService.addDriver(d1);

        DriverSelectionStrategy strategy = new NearestDriverStrategy();
        boolean assigned = orderService.assignDriverToOrder(order, strategy);

        assertFalse(assigned);
        assertEquals("PENDING", order.getStatus());
        assertNull(order.getAssignedDriver());

        verify(mockNotificationService, never()).sendNotification(anyString(), anyString());
    }

    @Test
    void testUpdateOrderStatusSendsNotification() {
        Order order = orderService.createOrder(customer);

        orderService.updateOrderStatus(order, "OUT_FOR_DELIVERY");

        assertEquals("OUT_FOR_DELIVERY", order.getStatus());

        verify(mockNotificationService, times(1)).sendNotification(
            "janaa",
            "Your order #" + order.getOrderId() + " status updated to: OUT_FOR_DELIVERY"
        );
    }
}