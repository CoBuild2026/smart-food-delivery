package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DriverTest {

    private BicycleDriver bicycleDriver;
    private MotorcycleDriver motorcycleDriver;
    private CarDriver carDriver;
    private EVDriver evDriverHighBattery;
    private EVDriver evDriverLowBattery;

    @BeforeEach
    void setUp() {
        bicycleDriver = new BicycleDriver(1, "Ahmad", 0.0, 0.0);
        motorcycleDriver = new MotorcycleDriver(2, "Omar", 0.0, 0.0);
        carDriver = new CarDriver(3, "Khaled", 0.0, 0.0);
        evDriverHighBattery = new EVDriver(4, "Sami", 0.0, 0.0, 80.0);
        evDriverLowBattery = new EVDriver(5, "Youssef", 0.0, 0.0, 10.0);
    }

    @Test
    void testBicycleDriverLimits() {
        assertTrue(bicycleDriver.canAcceptDelivery(4.0, 2.0));
        assertFalse(bicycleDriver.canAcceptDelivery(6.0, 2.0));

        bicycleDriver.setAvailable(false);
        assertFalse(bicycleDriver.canAcceptDelivery(3.0, 2.0));
    }

    @Test
    void testMotorcycleDriverLimits() {
        assertTrue(motorcycleDriver.canAcceptDelivery(10.0, 5.0));
        assertFalse(motorcycleDriver.canAcceptDelivery(20.0, 5.0));
    }

    @Test
    void testCarDriverLimits() {
        assertTrue(carDriver.canAcceptDelivery(50.0, 20.0));
        carDriver.setAvailable(false);
        assertFalse(carDriver.canAcceptDelivery(50.0, 20.0));
    }

    @Test
    void testEVDriverBatteryLimits() {
        assertTrue(evDriverHighBattery.canAcceptDelivery(10.0, 3.0));
        assertFalse(evDriverLowBattery.canAcceptDelivery(10.0, 3.0));

        evDriverLowBattery.setBatteryLevel(50.0);
        assertTrue(evDriverLowBattery.canAcceptDelivery(10.0, 3.0));
        assertEquals(50.0, evDriverLowBattery.getBatteryLevel());
    }

    @Test
    void testDriverAttributesAndDistance() {
        assertEquals(1, bicycleDriver.getDriverId());
        assertEquals("Ahmad", bicycleDriver.getName());
        assertEquals(1.0, bicycleDriver.getSpeed());
        assertEquals(5.0, bicycleDriver.distanceTo(3.0, 4.0));
    }
}