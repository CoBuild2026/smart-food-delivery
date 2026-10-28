
package service;

import domain.MenuItem;
import domain.Order;
import domain.StandardOrder;
import domain.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DeliveryCostTest {

    @Test
    public void testDeliveryFeeBasedOnDistance() {
        User customer = new User("Sujood", "pass123", "CUSTOMER");

        Order order = new StandardOrder(customer);
        order.addItem(new MenuItem("M1", "Burger", 20.0, true));

        order.setDeliveryDistance(4.0);

        DeliveryPolicy policy =
                new DistanceBasedDeliveryPolicy(2.0, 1.5);

        double fee = policy.calculateDeliveryFee(order);
        order.setDeliveryFee(fee);

        assertEquals(8.0, order.getDeliveryFee(), 0.01);
        assertEquals(28.0, order.getFinalTotal(), 0.01);
    }

    @Test
    public void testZeroDistance() {
        User customer = new User("Sujood", "pass123", "CUSTOMER");

        Order order = new StandardOrder(customer);
        order.setDeliveryDistance(0.0);

        DeliveryPolicy policy =
                new DistanceBasedDeliveryPolicy(2.0, 1.5);

        assertEquals(2.0, policy.calculateDeliveryFee(order), 0.01);
    }
}
