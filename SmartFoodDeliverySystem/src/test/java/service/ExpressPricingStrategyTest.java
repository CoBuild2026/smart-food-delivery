
package service;

import domain.MenuItem;
import domain.Order;
import domain.StandardOrder;
import domain.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ExpressPricingStrategyTest {

    @Test
    public void testExpressPricing() {
        User customer = new User("Sujood", "pass123", "CUSTOMER");
        Order order = new StandardOrder(customer);
        order.addItem(new MenuItem("M1", "Burger", 20.0, true));

        ExpressPricingStrategy strategy = new ExpressPricingStrategy(7.0);

        assertEquals(27.0, strategy.calculateFinalPrice(order), 0.01);
    }
}
