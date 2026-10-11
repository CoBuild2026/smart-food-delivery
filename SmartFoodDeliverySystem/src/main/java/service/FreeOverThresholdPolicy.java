package service;

import domain.Order;

public class FreeOverThresholdPolicy implements DeliveryPolicy {
    private double threshold;
    private double standardFee;

    public FreeOverThresholdPolicy(double threshold, double standardFee) {
        this.threshold = threshold;
        this.standardFee = standardFee;
    }

    @Override
    public double calculateDeliveryFee(Order order) {
        if (order.getTotalPrice() >= threshold) {
            return 0.0; 
        }
        return standardFee;
    }
}