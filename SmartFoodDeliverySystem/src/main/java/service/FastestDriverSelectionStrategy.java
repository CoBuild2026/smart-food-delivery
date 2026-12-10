package service;

import domain.Driver;
import java.util.List;

/**
 * Selects the eligible driver with the lowest estimated delivery time:
 * (distance from driver to the delivery point + delivery distance) / driver speed.
 */
public class FastestDriverSelectionStrategy implements DriverSelectionStrategy {

    @Override
    public Driver selectDriver(List<Driver> drivers, double distanceKm, double orderWeightKg) {
        return selectDriver(drivers, distanceKm, orderWeightKg, 0.0, 0.0);
    }

    @Override
    public Driver selectDriver(List<Driver> drivers, double distanceKm, double orderWeightKg,
                               double targetX, double targetY) {
        if (drivers == null) {
            return null;
        }

        Driver bestDriver = null;
        double minTime = Double.MAX_VALUE;

        for (Driver driver : drivers) {
            if (driver != null && driver.getSpeed() > 0
                    && driver.canAcceptDelivery(distanceKm, orderWeightKg)) {
                double estimatedTime = (driver.distanceTo(targetX, targetY) + distanceKm) / driver.getSpeed();
                if (estimatedTime < minTime) {
                    minTime = estimatedTime;
                    bestDriver = driver;
                }
            }
        }
        return bestDriver;
    }
}