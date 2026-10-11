package service;

import domain.Driver;
import java.util.List;

public class NearestDriverStrategy implements DriverSelectionStrategy {

    @Override
    public Driver selectDriver(List<Driver> drivers, double orderX, double orderY) {
        Driver nearest = null;
        double minDistance = Double.MAX_VALUE;

        for (Driver driver : drivers) {
            if (driver.isAvailable()) {
                double distance = driver.distanceTo(orderX, orderY);
                if (distance < minDistance) {
                    minDistance = distance;
                    nearest = driver;
                }
            }
        }
        return nearest; // يُرجع أقرب سائق متاح، أو null إذا لم يوجد أي سائق متاح
    }
}