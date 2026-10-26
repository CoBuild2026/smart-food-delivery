package service;

import domain.Order;
import domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

public class DeliveryPolicyTest {

    private Order order;

    @BeforeEach
    void setUp() {
        User user = new User("Jana", "pass", "CUSTOMER");
        NotificationService notificationServiceMock = Mockito.mock(NotificationService.class);
        OrderService orderService = new OrderService(notificationServiceMock);
        order = orderService.createOrder(user);
    }

    @Test
    void testStandardDeliveryPolicy() {
        DeliveryPolicy policy = new StandardDeliveryPolicy();
        assertEquals(5.0, policy.calculateDeliveryFee(order));
    }

    @Test
    void testExpressDeliveryPolicy() {
        DeliveryPolicy policy = new ExpressDeliveryPolicy();
        assertEquals(10.0, policy.calculateDeliveryFee(order));
    }

    @Test
    void testFreeOverThresholdPolicy() {
        DeliveryPolicy policy = new FreeOverThresholdPolicy(30.0, 5.0);
        
        // أقل من الـ 30 -> يدفع 5.0
        order.setTotalPrice(20.0);
        assertEquals(5.0, policy.calculateDeliveryFee(order));

        // أعلى من الـ 30 -> مجاني (0.0)
        order.setTotalPrice(40.0);
        assertEquals(0.0, policy.calculateDeliveryFee(order));
    }
}