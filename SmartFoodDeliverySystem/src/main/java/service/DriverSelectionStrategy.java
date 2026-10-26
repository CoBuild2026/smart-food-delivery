package service;

import domain.Driver;
import domain.Order;
import java.util.List;

// 1. Interface الاستراتيجية الرئيسية
public interface DriverSelectionStrategy {
    Driver selectDriver(Order order, List<Driver> drivers);
}

// 2. استراتيجية السائق الأقرب
class NearestDriverStrategy implements DriverSelectionStrategy {
    @Override
    public Driver selectDriver(Order order, List<Driver> drivers) {
        if (drivers == null || drivers.isEmpty()) {
            return null;
        }

        Driver nearest = null;
        double minDistance = Double.MAX_VALUE;

        for (Driver driver : drivers) {
            if (driver.isAvailable()) {
                double dist = driver.distanceTo(order.getDeliveryX(), order.getDeliveryY());
                if (dist < minDistance) {
                    minDistance = dist;
                    nearest = driver;
                }
            }
        }
        return nearest;
    }
}

// 3. استراتيجية السائق الأسرع
class FastestDriverStrategy implements DriverSelectionStrategy {
    @Override
    public Driver selectDriver(Order order, List<Driver> drivers) {
        if (drivers == null || drivers.isEmpty()) {
            return null;
        }

        Driver fastest = null;
        double minTime = Double.MAX_VALUE;

        for (Driver driver : drivers) {
            if (driver.isAvailable() && driver.getSpeed() > 0) {
                double distance = driver.distanceTo(order.getDeliveryX(), order.getDeliveryY());
                double time = distance / driver.getSpeed();
                if (time < minTime) {
                    minTime = time;
                    fastest = driver;
                }
            }
        }
        return fastest;
    }
}