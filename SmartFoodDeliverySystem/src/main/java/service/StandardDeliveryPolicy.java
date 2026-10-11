package service;

import domain.Order;

public class StandardDeliveryPolicy implements DeliveryPolicy {
    @Override
    public double calculateDeliveryFee(Order order) {
        return 5.0; 
    }
}