package domain;

public class CarDriver extends Driver {

    public CarDriver(int driverId, String name, double locationX, double locationY) {
        super(driverId, name, locationX, locationY);
    }

    /**
     * Creates a car driver with an explicit speed.
     *
     * @param driverId  driver id
     * @param name      driver name
     * @param locationX x coordinate
     * @param locationY y coordinate
     * @param speed     average speed used by the fastest-driver strategy
     */
    public CarDriver(int driverId, String name, double locationX, double locationY, double speed) {
        super(driverId, name, locationX, locationY, speed);
    }

    @Override
    public boolean canAcceptDelivery(double distanceKm, double orderWeightKg) {
        return isAvailable();
    }
}