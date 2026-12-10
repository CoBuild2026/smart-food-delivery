package domain;

public class MotorcycleDriver extends Driver {
    private static final double MAX_DISTANCE_KM = 15.0;

    public MotorcycleDriver(int driverId, String name, double locationX, double locationY) {
        super(driverId, name, locationX, locationY);
    }
    public MotorcycleDriver(int driverId, String name, double locationX, double locationY, double speed) {
        super(driverId, name, locationX, locationY, speed);
    }
    @Override
    public boolean canAcceptDelivery(double distanceKm, double orderWeightKg) {
        return isAvailable() && distanceKm <= MAX_DISTANCE_KM;
    }
}