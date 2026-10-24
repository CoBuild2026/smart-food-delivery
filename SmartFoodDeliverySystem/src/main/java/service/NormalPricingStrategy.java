package service;

import domain.Order;

public class NormalPricingStrategy implements PricingStrategy {
    @Override
    public double calculateFinalPrice(Order order) {
        return order.getTotalPrice();
    }
}