package service;

import domain.Order;

public class PromotionalPricingStrategy implements PricingStrategy {
    private double discountAmount;

    public PromotionalPricingStrategy(double discountAmount) {
        this.discountAmount = discountAmount;
    }

    @Override
    public double calculateFinalPrice(Order order) {
        double finalPrice = order.getTotalPrice() - discountAmount;
        return Math.max(0.0, finalPrice);
    }
}