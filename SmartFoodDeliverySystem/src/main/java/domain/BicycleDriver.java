package domain;

public class BicycleDriver extends Driver {
    private static final double MAX_DISTANCE_KM = 5.0;

    public BicycleDriver(int driverId, String name, double locationX, double locationY) {
        super(driverId, name, locationX, locationY);
    }

    @Override
    public boolean canAcceptDelivery(double distanceKm, double orderWeightKg) {
        return isAvailable() && distanceKm <= MAX_DISTANCE_KM;
    }
}