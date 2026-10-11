package service;

import domain.Order;

public interface DeliveryPolicy {
    double calculateDeliveryFee(Order order);
}