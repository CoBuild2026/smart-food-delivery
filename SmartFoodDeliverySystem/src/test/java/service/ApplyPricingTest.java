package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import domain.MenuItem;
import domain.Order;
import domain.User;

/** US4.3: the chosen pricing strategy changes the final bill. */
class ApplyPricingTest {

    private OrderService service;
    private Order order;

    @BeforeEach
    void setUp() {
        service = new OrderService(mock(NotificationService.class));
        order = service.createOrder(new User("ali", "pw", "CUSTOMER"));
        order.addItem(new MenuItem("M1", "Burger", 10.0, true), 2); // items = 20
        order.setDeliveryFee(4.0);
    }

    @Test
    @DisplayName("Normal pricing: items + delivery fee")
    void normal() {
        assertEquals(24.0, service.applyPricing(order, new NormalPricingStrategy()), 0.001);
        assertEquals(24.0, order.getFinalTotal(), 0.001);
    }

    @Test
    @DisplayName("Peak-hour pricing multiplies the items price")
    void peak() {
        assertEquals(34.0, service.applyPricing(order, new PeakHourPricingStrategy(1.5)), 0.001);
    }

    @Test
    @DisplayName("Promotional pricing subtracts the discount from items only")
    void promotional() {
        assertEquals(19.0, service.applyPricing(order, new PromotionalPricingStrategy(5.0)), 0.001);
    }

    @Test
    @DisplayName("Express order adds the type fee on top of the strategy price")
    void expressOrderAddsTypeFee() {
        Order express = service.createOrder("EXPRESS", new User("ali", "pw", "CUSTOMER"), null);
        express.addItem(new MenuItem("M1", "Burger", 10.0, true), 2);
        express.setDeliveryFee(4.0);
        // 20 + 3 (strategy) + 4 (delivery) + 5 (express order fee)
        assertEquals(32.0, service.applyPricing(express, new ExpressPricingStrategy(3.0)), 0.001);
    }
}