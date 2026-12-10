package service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import domain.CarDriver;
import domain.Driver;
import domain.MenuItem;
import domain.Order;
import domain.User;

/** Tests for quantity validation (US2.2), delivery zone / address (US2.3) and driver strategies (US3.2). */
class OrderRulesTest {

    private OrderService service;
    private User customer;
    private MenuItem burger;

    @BeforeEach
    void setUp() {
        service = new OrderService(mock(NotificationService.class));
        customer = new User("Jana", "pw", "CUSTOMER");
        burger = new MenuItem("M1", "Burger", 10.0, true);
    }

    @Test
    @DisplayName("US2.1: quantity multiplies the item price in the total")
    void quantityIsIncludedInTotal() {
        Order order = service.createOrder(customer);
        order.addItem(burger, 3);
        assertEquals(30.0, order.getTotalPrice(), 0.001);
        assertEquals(3, order.getQuantity(burger));
    }

    @Test
    @DisplayName("US2.2: adding the same item twice increases its quantity")
    void sameItemIncreasesQuantity() {
        Order order = service.createOrder(customer);
        order.addItem(burger);
        order.addItem(burger, 2);
        assertEquals(30.0, order.getTotalPrice(), 0.001);
    }

    @Test
    @DisplayName("US2.2: zero or negative quantity is rejected")
    void invalidQuantityRejected() {
        Order order = service.createOrder(customer);
        order.addItem(burger, 1);
        order.addItem(new MenuItem("M2", "Pizza", 12.0, true), 0);
        assertTrue(order.hasInvalidQuantity());
        assertFalse(service.placeOrder(order));

        Order negative = service.createOrder(customer);
        negative.addItem(burger, -2);
        assertFalse(service.placeOrder(negative));
    }

    @Test
    @DisplayName("US2.3: restaurant outside the delivery zone is rejected")
    void outsideDeliveryZoneRejected() {
        service.setMaxDeliveryRadius(5.0);
        Order order = service.createOrder(customer);
        order.addItem(burger, 2);
        order.setRestaurantLocation(0, 0);
        order.setDeliveryLocation(6, 8); // 10 km away
        assertFalse(service.placeOrder(order));
    }

    @Test
    @DisplayName("US2.3: restaurant inside the delivery zone is accepted")
    void insideDeliveryZoneAccepted() {
        service.setMaxDeliveryRadius(5.0);
        Order order = service.createOrder(customer);
        order.addItem(burger, 2);
        order.setRestaurantLocation(0, 0);
        order.setDeliveryLocation(3, 4); // exactly 5 km
        assertTrue(service.placeOrder(order));
    }

    @Test
    @DisplayName("US2.3: invalid delivery address is rejected")
    void invalidAddressRejected() {
        Order blank = service.createOrder(customer);
        blank.addItem(burger);
        blank.setDeliveryAddress("   ");
        assertFalse(service.placeOrder(blank));

        Order nan = service.createOrder(customer);
        nan.addItem(burger);
        nan.setDeliveryLocation(Double.NaN, 1.0);
        assertFalse(service.placeOrder(nan));
    }

    @Test
    @DisplayName("US2.3: valid text address is accepted")
    void validAddressAccepted() {
        Order order = service.createOrder(customer);
        order.addItem(burger);
        order.setDeliveryAddress("12 Main Street");
        assertEquals("12 Main Street", order.getDeliveryAddress());
        assertTrue(service.placeOrder(order));
    }

    @Test
    @DisplayName("US3.2: nearest strategy measures distance from the delivery location")
    void nearestUsesTarget() {
        Driver nearOrigin = new CarDriver(1, "A", 0, 0);
        Driver nearTarget = new CarDriver(2, "B", 9, 9);
        List<Driver> drivers = Arrays.asList(nearOrigin, nearTarget);
        assertSame(nearTarget,
                new NearestAvailableDriverStrategy().selectDriver(drivers, 3.0, 1.0, 10, 10));
    }

    @Test
    @DisplayName("US3.2: fastest strategy prefers the driver with the lowest estimated time")
    void fastestUsesSpeedAndLocation() {
        Driver slowClose = new CarDriver(1, "Slow", 1, 1, 1.0);
        Driver fastFar = new CarDriver(2, "Fast", 9, 9, 10.0);
        List<Driver> drivers = Arrays.asList(slowClose, fastFar);
        assertSame(fastFar,
                new FastestDriverSelectionStrategy().selectDriver(drivers, 3.0, 1.0, 0, 0));
    }

    @Test
    @DisplayName("US3.2: fastest strategy returns null when no driver is eligible")
    void fastestNoDriver() {
        Driver busy = new CarDriver(1, "Busy", 0, 0);
        busy.setAvailable(false);
        assertNull(new FastestDriverSelectionStrategy().selectDriver(Arrays.asList(busy), 3.0, 1.0));
        assertNull(new FastestDriverSelectionStrategy().selectDriver(null, 3.0, 1.0));
    }
}