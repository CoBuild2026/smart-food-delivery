package domain;

public class EVDriver extends Driver {
    private double batteryLevel;
    private static final double MIN_BATTERY_REQUIRED = 20.0;

    public EVDriver(int driverId, String name, double locationX, double locationY, double batteryLevel) {
        super(driverId, name, locationX, locationY);
        this.batteryLevel = batteryLevel;
    }
    public EVDriver(int driverId, String name, double locationX, double locationY,
            double batteryLevel, double speed) {
super(driverId, name, locationX, locationY, speed);
this.batteryLevel = batteryLevel;
}
    public double getBatteryLevel() {
        return batteryLevel;
    }

    public void setBatteryLevel(double batteryLevel) {
        this.batteryLevel = batteryLevel;
    }

    @Override
    public boolean canAcceptDelivery(double distanceKm, double orderWeightKg) {
        // حساب الاستهلاك: 2% لكل كم + 1% لكل كغم
        double estimatedConsumption = (distanceKm * 2.0) + (orderWeightKg * 1.0);
        double remainingBattery = batteryLevel - estimatedConsumption;
        
        return isAvailable() && remainingBattery >= MIN_BATTERY_REQUIRED;
    }
}