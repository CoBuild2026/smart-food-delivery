package service;

import domain.Order;
import domain.User;
import domain.MenuItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class PaymentServiceTest {

    private Order order;
    private PaymentService paymentServiceMock;
    private OrderService orderService;
    private CashPaymentService cashService;
    private NotificationService notificationServiceMock;

    @BeforeEach
    public void setUp() {
        notificationServiceMock = Mockito.mock(NotificationService.class);
        orderService = new OrderService(notificationServiceMock);

        User customer = new User("Sujood", "pass123", "CUSTOMER");
        order = orderService.createOrder(customer);

        order.addItem(new MenuItem("M1", "Burger", 25.0, true));

        cashService = new CashPaymentService(orderService);
        paymentServiceMock = Mockito.mock(PaymentService.class);
    }

    @Test
    @DisplayName("US4.4: Process valid cash payment successfully")
    public void testCashPaymentSuccess() {
        boolean success = cashService.processPayment(order.getOrderId(), 25.0);

        assertTrue(success);
    }

    @Test
    @DisplayName("US4.4: Record successful payment")
    public void testPaymentStatusRecorded() {
        assertFalse(order.isPaid());

        assertTrue(cashService.processPayment(order.getOrderId(), 25.0));

        assertTrue(order.isPaid());
    }

    @Test
    @DisplayName("US4.4: Reject invalid payment amount")
    public void testInvalidPaymentAmountFails() {
        assertFalse(cashService.processPayment(order.getOrderId(), -10.0));
        assertFalse(order.isPaid());
    }

    @Test
    @DisplayName("US4.4: Reject payment less than total")
    public void testInsufficientPaymentFails() {
        assertFalse(cashService.processPayment(order.getOrderId(), 20.0));
        assertFalse(order.isPaid());
    }

    @Test
    @DisplayName("US4.4: Reject payment greater than total")
    public void testExcessPaymentFails() {
        assertFalse(cashService.processPayment(order.getOrderId(), 30.0));
        assertFalse(order.isPaid());
    }

    @Test
    @DisplayName("US4.4: Reject duplicate payment")
    public void testDuplicatePaymentRejected() {
        assertTrue(cashService.processPayment(order.getOrderId(), 25.0));

        assertFalse(cashService.processPayment(order.getOrderId(), 25.0));
    }

    @Test
    @DisplayName("US4.4: Reject payment for nonexistent order")
    public void testNonexistentOrderPaymentFails() {
        assertFalse(cashService.processPayment(-1, 25.0));
    }

    @Test
    @DisplayName("US4.4: Mock payment service interaction")
    public void testMockedPaymentService() {
        when(paymentServiceMock.processPayment(order.getOrderId(), 25.0))
                .thenReturn(true);

        boolean result = paymentServiceMock.processPayment(order.getOrderId(), 25.0);

        assertTrue(result);
        verify(paymentServiceMock, times(1))
                .processPayment(order.getOrderId(), 25.0);
    }

    @Test
    public void testPaymentIncludesDeliveryFee() {
        User customer = new User("Sujood", "pass123", "CUSTOMER");
        OrderService localOrderService = new OrderService(notificationServiceMock);

        Order localOrder = localOrderService.createOrder(customer);
        localOrder.addItem(new MenuItem("M1", "Burger", 20.0, true));
        localOrder.setDeliveryFee(8.0);

        CashPaymentService paymentService =
                new CashPaymentService(localOrderService);

        assertFalse(paymentService.processPayment(
                localOrder.getOrderId(), 20.0));

        assertTrue(paymentService.processPayment(
                localOrder.getOrderId(), 28.0));

        assertTrue(localOrder.isPaid());
    }
}