package domain;

public class Driver {
    private int driverId;
    private String name;
    private boolean isAvailable;
    private double locationX;
    private double locationY;

    public Driver(int driverId, String name, double locationX, double locationY) {
        this.driverId = driverId;
        this.name = name;
        this.isAvailable = true;   
        this.locationX = locationX;
        this.locationY = locationY;
    }

    public int getDriverId() {
        return driverId;
    }

    public String getName() {
        return name;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public double getLocationX() {
        return locationX;
    }

    public double getLocationY() {
        return locationY;
    }

    public double distanceTo(double targetX, double targetY) {
        double dx = this.locationX - targetX;
        double dy = this.locationY - targetY;
        return Math.sqrt(dx * dx + dy * dy);
    }
}