package service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import domain.MenuItem;
import domain.Order;
import domain.User;

public class OrderServiceTest {

    private OrderService orderService;
    private User customer;

    @BeforeEach
    public void setUp() {
        orderService = new OrderService();
        customer = new User("Jana", "password123", "CUSTOMER");
    }

    @Test
    @DisplayName("US2.1: Place order and calculate correct total")
    public void testCreateOrderAndCalculateTotal() {
        Order order = orderService.createOrder(customer);
        MenuItem burger = new MenuItem("M1", "Burger", 12.50, true);
        MenuItem pizza = new MenuItem("M2", "Pizza", 20.00, true);

        order.addItem(burger);
        order.addItem(pizza);

        assertEquals("PENDING", order.getStatus());
        assertEquals(32.50, order.getTotalPrice(), 0.01);
    }

    @Test
    @DisplayName("US2.3: Enforce Standard and Free delivery policies")
    public void testDeliveryPolicies() {
        Order order = orderService.createOrder(customer);
        order.addItem(new MenuItem("M1", "Burger", 12.50, true));
        order.addItem(new MenuItem("M2", "Pizza", 20.00, true));

        DeliveryPolicy standardPolicy = new StandardDeliveryPolicy();
        DeliveryPolicy freePolicy = new FreeOverThresholdPolicy(30.0, 5.0);

        assertEquals(5.0, standardPolicy.calculateDeliveryFee(order), 0.01);
        assertEquals(0.0, freePolicy.calculateDeliveryFee(order), 0.01);
    }

    @Test
    @DisplayName("US2.4: Cancel pending order successfully")
    public void testCancelPendingOrder() {
        Order order = orderService.createOrder(customer);
        boolean cancelled = orderService.cancelOrder(order.getOrderId());

        assertTrue(cancelled);
        assertEquals("CANCELLED", order.getStatus());
    }
}