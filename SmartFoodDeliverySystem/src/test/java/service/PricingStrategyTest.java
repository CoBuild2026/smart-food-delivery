package service;

import domain.MenuItem;
import domain.Order;
import domain.StandardOrder;
import domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PricingStrategyTest {

    private Order order;

    @BeforeEach
    public void setUp() {
        User customer = new User("Sujood", "pass123", "CUSTOMER");
        order = new StandardOrder(customer);
        order.addItem(new MenuItem("M1", "Burger", 10.0, true));
        order.addItem(new MenuItem("M2", "Pizza", 15.0, true));     }

    @Test
    @DisplayName("US4.3: Calculate price with Normal Pricing")
    public void testNormalPricing() {
        PricingStrategy strategy = new NormalPricingStrategy();
        assertEquals(25.0, strategy.calculateFinalPrice(order), 0.01);
    }

    @Test
    @DisplayName("US4.3: Calculate price with Peak Hour Surge (20%)")
    public void testPeakHourPricing() {
        PricingStrategy strategy = new PeakHourPricingStrategy(1.20);
        assertEquals(30.0, strategy.calculateFinalPrice(order), 0.01);
    }

    @Test
    @DisplayName("US4.3: Calculate price with Promotional Discount")
    public void testPromotionalPricing() {
        PricingStrategy strategy = new PromotionalPricingStrategy(5.0);
        assertEquals(20.0, strategy.calculateFinalPrice(order), 0.01);
    }
    @Test
    @DisplayName("US4.3: Promotional price cannot be negative")
    public void testPromotionalPriceCannotBeNegative() {
        PricingStrategy strategy = new PromotionalPricingStrategy(30.0);

        assertEquals(0.0, strategy.calculateFinalPrice(order), 0.01);
    }

    @Test
    @DisplayName("US4.3: Promotional pricing with zero discount")
    public void testPromotionalPricingWithZeroDiscount() {
        PricingStrategy strategy = new PromotionalPricingStrategy(0.0);

        assertEquals(25.0, strategy.calculateFinalPrice(order), 0.01);
    }
    @Test
    @DisplayName("US4.3: Calculate price with Express Delivery")
    public void testExpressPricing() {
        PricingStrategy strategy = new ExpressPricingStrategy(7.0);

        assertEquals(32.0, strategy.calculateFinalPrice(order), 0.01);
    }
}