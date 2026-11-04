package service;

import domain.Driver;
import java.util.List;

public class FastestDriverSelectionStrategy implements DriverSelectionStrategy {

    @Override
    public Driver selectDriver(List<Driver> drivers, double distanceKm, double orderWeightKg) {
        if (drivers == null) return null;

        Driver bestDriver = null;
        double minTime = Double.MAX_VALUE;

        for (Driver driver : drivers) {
            if (driver.canAcceptDelivery(distanceKm, orderWeightKg)) {
                // حساب المسافة الافتراضية أو الاعتماد على مسافة الطلب
                // افتراض سرعة التوصيل والسفر للسائق
                double estimatedTime = distanceKm / 40.0; 

                if (estimatedTime < minTime) {
                    minTime = estimatedTime;
                    bestDriver = driver;
                }
            }
        }
        return bestDriver;
    }
}