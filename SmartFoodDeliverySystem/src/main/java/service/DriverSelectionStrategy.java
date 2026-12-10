package service;

import domain.Driver;
import java.util.List;

public interface DriverSelectionStrategy {
    Driver selectDriver(List<Driver> drivers, double distanceKm, double orderWeightKg);

    /**
     * Selects a driver taking the delivery location into account. By default the
     * location is ignored and the three-argument version is used.
     *
     * @param drivers       candidate drivers
     * @param distanceKm    delivery distance in km
     * @param orderWeightKg order weight in kg
     * @param targetX       delivery x coordinate
     * @param targetY       delivery y coordinate
     * @return the selected driver, or null if none is eligible
     */
    default Driver selectDriver(List<Driver> drivers, double distanceKm, double orderWeightKg,
                                double targetX, double targetY) {
        return selectDriver(drivers, distanceKm, orderWeightKg);
    }
}