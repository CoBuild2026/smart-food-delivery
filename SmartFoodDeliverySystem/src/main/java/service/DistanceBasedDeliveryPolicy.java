
package service;

import domain.Order;

public class DistanceBasedDeliveryPolicy implements DeliveryPolicy {

    private double baseFee;
    private double feePerDistanceUnit;

    public DistanceBasedDeliveryPolicy(double baseFee,
                                       double feePerDistanceUnit) {
        this.baseFee = baseFee;
        this.feePerDistanceUnit = feePerDistanceUnit;
    }

    @Override
    public double calculateDeliveryFee(Order order) {
        return baseFee
                + order.getDeliveryDistance() * feePerDistanceUnit;
    }
}
