package service;

import domain.Order;

public class CashPaymentService implements PaymentService {

    private OrderService orderService;

    public CashPaymentService(OrderService orderService) {
        this.orderService = orderService;
    }

    @Override
    public boolean processPayment(int orderId, double amount) {
        if (amount <= 0) {
            return false;
        }

        Order order = orderService.getOrder(orderId); // أو findOrderById حسب المعرف عندك

        if (order == null || order.isPaid()) {
            return false;
        }

        if (Math.abs(amount - order.getFinalTotal()) > 0.01) {
            return false;
        }

        order.setPaid(true);

        System.out.println("Cash payment of $" + amount
                + " received for order #" + orderId);

        return true;
    }
}