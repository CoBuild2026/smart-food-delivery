package service;

import domain.MenuItem;
import domain.Order;
import domain.StandardOrder;
import domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class OrderStatusLifecycleTest {

    private Order order;

    @BeforeEach
    public void setUp() {
        User customer = new User("Sujood", "pass123", "CUSTOMER");
        order = new StandardOrder(customer);
        order.addItem(new MenuItem("M1", "Burger", 10.0, true));
    }

    @Test
    @DisplayName("US4.1: Valid status lifecycle transition")
    public void testValidStatusTransitions() {
        assertTrue(order.updateStatus("CONFIRMED"));
        assertTrue(order.updateStatus("PREPARING"));
        assertTrue(order.updateStatus("READY"));
        assertTrue(order.updateStatus("OUT_FOR_DELIVERY"));
        assertTrue(order.updateStatus("DELIVERED"));
        assertEquals("DELIVERED", order.getStatus());
    }

    @Test
    @DisplayName("US4.1: Reject invalid status transition")
    public void testInvalidStatusTransition() {
        assertFalse(order.updateStatus("DELIVERED"));
        assertEquals("PENDING", order.getStatus());
    }

    @Test
    @DisplayName("US4.1: Reject status modification after order is DELIVERED")
    public void testModifyDeliveredOrderFails() {
        order.updateStatus("CONFIRMED");
        order.updateStatus("PREPARING");
        order.updateStatus("READY");
        order.updateStatus("OUT_FOR_DELIVERY");
        order.updateStatus("DELIVERED");

        assertFalse(order.updateStatus("PREPARING"));
        assertEquals("DELIVERED", order.getStatus());
    }
    
    @Test
    @DisplayName("US4.1: Reject status modification after order is CANCELLED")
    public void testModifyCancelledOrderFails() {
        assertTrue(order.cancelOrder());

        assertFalse(order.updateStatus("CONFIRMED"));
        assertEquals("CANCELLED", order.getStatus());
    }

@Test
@DisplayName("US4.1: Reject invalid transition from CONFIRMED")
public void testInvalidTransitionFromConfirmed() {
    assertTrue(order.updateStatus("CONFIRMED"));

    assertFalse(order.updateStatus("READY"));
    assertEquals("CONFIRMED", order.getStatus());
}

@Test
@DisplayName("US4.1: Delivered order cannot be modified")
public void testDeliveredOrderItemsCannotBeModified() {
    order.updateStatus("CONFIRMED");
    order.updateStatus("PREPARING");
    order.updateStatus("READY");
    order.updateStatus("OUT_FOR_DELIVERY");
    order.updateStatus("DELIVERED");

    int itemsBefore = order.getItems().size();

    order.addItem(new MenuItem("M2", "Pizza", 15.0, true));
    order.removeItem(order.getItems().get(0));

    assertEquals(itemsBefore, order.getItems().size());
}

}