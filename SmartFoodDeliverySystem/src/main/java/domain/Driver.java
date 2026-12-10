package domain;

public abstract class Driver {
    private int driverId;
    private String name;
    private boolean isAvailable;
    private double locationX;
    private double locationY;
    private double speed;
    private String contactAddress;
    
    public Driver(int driverId, String name, double locationX, double locationY) {
        this(driverId, name, locationX, locationY, 1.0);
    }

    public Driver(int driverId, String name, double locationX, double locationY, double speed) {
        this.driverId = driverId;
        this.name = name;
        this.isAvailable = true;
        this.locationX = locationX;
        this.locationY = locationY;
        this.speed = speed;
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

    public String getContactAddress() {
        return contactAddress;
    }

    /**
     * Sets the address used to notify this driver.
     *
     * @param contactAddress the contact address (e.g. email)
     */
    public void setContactAddress(String contactAddress) {
        this.contactAddress = contactAddress;
    }
    public double getSpeed() {
        return speed;
    }

    public double distanceTo(double targetX, double targetY) {
        double dx = this.locationX - targetX;
        double dy = this.locationY - targetY;
        return Math.sqrt(dx * dx + dy * dy);
    }

    // Polymorphic Rule Check (US5.4)
    public abstract boolean canAcceptDelivery(double distanceKm, double orderWeightKg);
}