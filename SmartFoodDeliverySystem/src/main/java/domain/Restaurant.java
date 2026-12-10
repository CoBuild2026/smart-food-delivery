package domain;
import java.util.ArrayList;
import java.util.List;

public class Restaurant {
	private String id;
    private String name;
    private boolean isOpen;
    private List<MenuItem> menu;
    private double locationX;
    private double locationY;
    private String contactAddress;
    public Restaurant(String id, String name, boolean isOpen) {
        this.id = id;
        this.name = name;
        this.isOpen = isOpen;
        this.menu = new ArrayList<>();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public boolean isOpen() { return isOpen; }
    public List<MenuItem> getMenu() { return menu; }
    public String getContactAddress() { return contactAddress; }

    /**
     * Sets the address used to notify this restaurant about orders.
     *
     * @param contactAddress the contact address (e.g. email)
     */
    public void setContactAddress(String contactAddress) { this.contactAddress = contactAddress; }
    public double getLocationX() { return locationX; }
    public double getLocationY() { return locationY; }

    /**
     * Sets the restaurant location used for delivery-zone and distance checks.
     *
     * @param x x coordinate (km)
     * @param y y coordinate (km)
     */
    public void setLocation(double x, double y) {
        this.locationX = x;
        this.locationY = y;
    }
    
    public void setOpen(boolean open) { isOpen = open; }
    public void addMenuItem(MenuItem item) { this.menu.add(item); }
}
