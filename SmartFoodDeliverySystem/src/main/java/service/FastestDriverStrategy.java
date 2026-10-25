
package service;

import domain.Driver;
import java.util.List;

public class FastestDriverStrategy implements DriverSelectionStrategy {

    @Override
    public Driver selectDriver(List<Driver> drivers,
                               double orderX, double orderY) {
        Driver fastest = null;
        double minTime = Double.MAX_VALUE;

        for (Driver driver : drivers) {
            if (driver.isAvailable() && driver.getSpeed() > 0) {
                double distance = driver.distanceTo(orderX, orderY);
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
