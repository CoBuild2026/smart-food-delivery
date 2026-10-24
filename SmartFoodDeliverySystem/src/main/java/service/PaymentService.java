package service;

public interface PaymentService {
    boolean processPayment(int orderId, double amount);
}