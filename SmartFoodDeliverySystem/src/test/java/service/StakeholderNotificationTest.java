package service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import domain.CarDriver;
import domain.Driver;
import domain.MenuItem;
import domain.Order;
import domain.User;

/** Observer pattern: restaurant and driver notifications. */
class StakeholderNotificationTest {

    private NotificationService notifier;
    private OrderService service;
    private Order order;

    @BeforeEach
    void setUp() {
        notifier = mock(NotificationService.class);
        service = new OrderService(notifier);
        order = service.createOrder(new User("ali", "pw", "CUSTOMER"));
        order.addItem(new MenuItem("M1", "Burger", 10.0, true));
    }

    @Test
    @DisplayName("Restaurant is notified when the order status changes")
    void restaurantNotified() {
        order.setRestaurantContact("rest@example.com");
        service.updateOrderStatus(order.getOrderId(), "CONFIRMED");
        verify(notifier).sendNotification(eq("rest@example.com"), contains("CONFIRMED"));
    }

    @Test
    @DisplayName("No restaurant contact means no restaurant notification")
    void restaurantWithoutContactNotNotified() {
        service.updateOrderStatus(order.getOrderId(), "CONFIRMED");
        verify(notifier, never()).sendNotification(eq("rest@example.com"), anyString());
    }

    @Test
    @DisplayName("Driver is notified when assigned")
    void driverNotifiedOnAssignment() {
        Driver driver = new CarDriver(1, "Khaled", 0, 0);
        driver.setContactAddress("driver@example.com");
        service.addDriver(driver);
        service.setDriverSelectionStrategy(new NearestAvailableDriverStrategy());

        service.assignDriverToOrder(order.getOrderId());

        verify(notifier).sendNotification(eq("driver@example.com"), contains("assigned"));
    }

    @Test
    @DisplayName("Driver is notified when the order is ready for pickup")
    void driverNotifiedWhenReady() {
        Driver driver = new CarDriver(1, "Khaled", 0, 0);
        driver.setContactAddress("driver@example.com");
        service.addDriver(driver);
        service.setDriverSelectionStrategy(new NearestAvailableDriverStrategy());
        service.assignDriverToOrder(order.getOrderId());

        service.updateOrderStatus(order.getOrderId(), "CONFIRMED");
        service.updateOrderStatus(order.getOrderId(), "PREPARING");
        service.updateOrderStatus(order.getOrderId(), "READY");

        verify(notifier).sendNotification(eq("driver@example.com"), contains("ready for pickup"));
    }

    @Test
    @DisplayName("Driver without contact is never notified")
    void driverWithoutContactNotNotified() {
        service.addDriver(new CarDriver(1, "Khaled", 0, 0));
        service.setDriverSelectionStrategy(new NearestAvailableDriverStrategy());
        service.assignDriverToOrder(order.getOrderId());

        verify(notifier, never()).sendNotification(eq("driver@example.com"), any());
    }
}