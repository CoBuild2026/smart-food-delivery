package service;

import domain.Driver;
import java.util.List;

public class NearestAvailableDriverStrategy implements DriverSelectionStrategy {

    @Override
    public Driver selectDriver(List<Driver> drivers, double distanceKm, double orderWeightKg) {
        if (drivers == null || drivers.isEmpty()) {
            return null;
        }

        Driver bestDriver = null;
        double minDistance = Double.MAX_VALUE;

        for (Driver driver : drivers) {
            if (driver != null && driver.canAcceptDelivery(distanceKm, orderWeightKg)) {
                // حساب المسافة الاعتبارية أو المسافة المباشرة
                double dist = driver.distanceTo(0.0, 0.0);
                if (dist < minDistance) {
                    minDistance = dist;
                    bestDriver = driver;
                }
            }
        }
        return bestDriver;
    }
}