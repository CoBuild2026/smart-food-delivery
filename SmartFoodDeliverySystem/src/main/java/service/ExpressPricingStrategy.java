
package service;

import domain.Order;

public class ExpressPricingStrategy implements PricingStrategy {
    private double expressFee;

    public ExpressPricingStrategy(double expressFee) {
        this.expressFee = expressFee;
    }

    @Override
    public double calculateFinalPrice(Order order) {
        return order.getTotalPrice() + expressFee;
    }
}
