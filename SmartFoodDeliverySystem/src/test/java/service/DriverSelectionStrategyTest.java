package service;

import domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DriverSelectionStrategyTest {

    private NearestAvailableDriverStrategy strategy;
    private BicycleDriver bicycleDriver;
    private CarDriver carDriver;
    private EVDriver evDriverLowBattery;

    @BeforeEach
    void setUp() {
        strategy = new NearestAvailableDriverStrategy();
        bicycleDriver = new BicycleDriver(1, "Ahmad", 1.0, 0.0);
        carDriver = new CarDriver(2, "Khaled", 3.0, 0.0);
        evDriverLowBattery = new EVDriver(3, "Sami", 0.5, 0.0, 10.0);
    }

    @Test
    void testSelectsNearestValidDriverForShortDistance() {
        List<Driver> drivers = Arrays.asList(bicycleDriver, carDriver, evDriverLowBattery);
        Driver selected = strategy.selectDriver(drivers, 3.0, 2.0);
        assertEquals(bicycleDriver, selected);
    }

    @Test
    void testSelectsCarWhenDistanceExceedsBicycleLimit() {
        List<Driver> drivers = Arrays.asList(bicycleDriver, carDriver, evDriverLowBattery);
        Driver selected = strategy.selectDriver(drivers, 10.0, 2.0);
        assertEquals(carDriver, selected);
    }

    @Test
    void testReturnsNullWhenNoDriverAvailable() {
        bicycleDriver.setAvailable(false);
        carDriver.setAvailable(false);
        List<Driver> drivers = Arrays.asList(bicycleDriver, carDriver, evDriverLowBattery);
        Driver selected = strategy.selectDriver(drivers, 3.0, 2.0);
        assertNull(selected);
    }

    @Test
    void testReturnsNullForEmptyOrNullList() {
        assertNull(strategy.selectDriver(null, 3.0, 2.0));
        assertNull(strategy.selectDriver(Collections.emptyList(), 3.0, 2.0));
    }
}