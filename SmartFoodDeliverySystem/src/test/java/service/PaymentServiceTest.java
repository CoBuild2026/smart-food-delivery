package service;

import domain.Order;
import domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class PaymentServiceTest {

    private Order order;
    private PaymentService paymentServiceMock;

    @BeforeEach
    public void setUp() {
        User customer = new User("Sujood", "pass123", "CUSTOMER");
        order = new Order(customer);
        paymentServiceMock = Mockito.mock(PaymentService.class);
    }

    @Test
    @DisplayName("US4.4: Process valid cash payment successfully")
    public void testCashPaymentSuccess() {
        PaymentService cashService = new CashPaymentService();
        boolean success = cashService.processPayment(order.getOrderId(), 25.0);
        assertTrue(success);
    }

    @Test
    @DisplayName("US4.4: Reject invalid payment amount")
    public void testInvalidPaymentAmountFails() {
        PaymentService cashService = new CashPaymentService();
        boolean success = cashService.processPayment(order.getOrderId(), -10.0);
        assertFalse(success);
    }

    @Test
    @DisplayName("US4.4: Mock payment service interaction")
    public void testMockedPaymentService() {
        when(paymentServiceMock.processPayment(order.getOrderId(), 25.0)).thenReturn(true);

        boolean result = paymentServiceMock.processPayment(order.getOrderId(), 25.0);

        assertTrue(result);
        verify(paymentServiceMock, times(1)).processPayment(order.getOrderId(), 25.0);
    }
}