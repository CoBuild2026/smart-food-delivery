package service;

import domain.Order;

public class PeakHourPricingStrategy implements PricingStrategy {
    private double surgeMultiplier;

    public PeakHourPricingStrategy(double surgeMultiplier) {
        this.surgeMultiplier = surgeMultiplier;
    }

    @Override
    public double calculateFinalPrice(Order order) {
        return order.getTotalPrice() * surgeMultiplier;
    }
}