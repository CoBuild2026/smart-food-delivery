package service;

import domain.Driver;
import java.util.List;

/** Selects the eligible driver closest to the delivery location. */
public class NearestAvailableDriverStrategy implements DriverSelectionStrategy {

    @Override
    public Driver selectDriver(List<Driver> drivers, double distanceKm, double orderWeightKg) {
        return selectDriver(drivers, distanceKm, orderWeightKg, 0.0, 0.0);
    }

    @Override
    public Driver selectDriver(List<Driver> drivers, double distanceKm, double orderWeightKg,
                               double targetX, double targetY) {
        if (drivers == null || drivers.isEmpty()) {
            return null;
        }

        Driver bestDriver = null;
        double minDistance = Double.MAX_VALUE;

        for (Driver driver : drivers) {
            if (driver != null && driver.canAcceptDelivery(distanceKm, orderWeightKg)) {
                double dist = driver.distanceTo(targetX, targetY);
                if (dist < minDistance) {
                    minDistance = dist;
                    bestDriver = driver;
                }
            }
        }
        return bestDriver;
    }
}