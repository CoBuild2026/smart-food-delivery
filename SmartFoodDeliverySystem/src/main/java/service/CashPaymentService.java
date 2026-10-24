package service;

public class CashPaymentService implements PaymentService {
    @Override
    public boolean processPayment(int orderId, double amount) {
        if (amount <= 0) {
            return false;
        }
        System.out.println("Cash payment of $" + amount + " received for order #" + orderId);
        return true;
    }
}