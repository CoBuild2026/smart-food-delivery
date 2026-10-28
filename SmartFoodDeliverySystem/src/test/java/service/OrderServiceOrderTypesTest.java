package service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import domain.ExpressOrder;
import domain.MenuItem;
import domain.Order;
import domain.ScheduledOrder;
import domain.User;

/**
 * Tests that OrderService creates the right order types and applies
 * type-specific validation in placeOrder.
 */
class OrderServiceOrderTypesTest {

    private NotificationService notificationService;
    private DateTimeService clock;
    private OrderService orderService;
    private User customer;

    @BeforeEach
    void setUp() {
        notificationService = mock(NotificationService.class);
        clock = mock(DateTimeService.class);
        when(clock.now()).thenReturn(LocalDateTime.of(2026, 1, 1, 12, 0));

        orderService = new OrderService(notificationService, clock);
        customer = new User("ali", "pw", "CUSTOMER");
    }

    private MenuItem availableItem() {
        return new MenuItem("M1","Burger", 10.0, true);
    }

    @Test
    void createOrderExpressReturnsExpressOrder() {
        Order order = orderService.createOrder("EXPRESS", customer, null);

        assertTrue(order instanceof ExpressOrder);
        assertEquals("EXPRESS", order.getOrderType());
    }

    @Test
    void placeOrderRejectsScheduledOrderInThePast() {
        Order order = orderService.createOrder("SCHEDULED", customer,
                LocalDateTime.of(2026, 1, 1, 10, 0));
        order.addItem(availableItem());

        assertFalse(orderService.placeOrder(order));
    }

    @Test
    void placeOrderAcceptsScheduledOrderInTheFuture() {
        Order order = orderService.createOrder("SCHEDULED", customer,
                LocalDateTime.of(2026, 1, 1, 18, 0));
        order.addItem(availableItem());

        assertTrue(orderService.placeOrder(order));
    }
}