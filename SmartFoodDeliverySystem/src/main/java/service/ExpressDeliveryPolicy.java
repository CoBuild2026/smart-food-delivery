package service;

import domain.Order;

public class ExpressDeliveryPolicy implements DeliveryPolicy {
    private double expressFee;

    public ExpressDeliveryPolicy() {
        this.expressFee = 10.0; // رسم توصيل سريع ثابت
    }

    public ExpressDeliveryPolicy(double expressFee) {
        this.expressFee = expressFee;
    }

    @Override
    public double calculateDeliveryFee(Order order) {
        // رسوم التوصيل السريع تكون أعلى من التوصيل العادي
        return expressFee;
    }
}