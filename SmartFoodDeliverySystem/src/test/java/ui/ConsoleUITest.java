package ui;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Arrays;

import org.junit.jupiter.api.Test;

import domain.BicycleDriver;
import domain.CarDriver;
import domain.EVDriver;
import domain.MenuItem;
import domain.Restaurant;
import domain.User;
import service.AuthService;
import service.CashPaymentService;
import service.DistanceBasedDeliveryPolicy;
import service.NotificationService;
import service.NearestAvailableDriverStrategy;
import service.OrderService;
import service.RestaurantCatalogService;

/**
 * Drives the console UI with scripted keyboard input and checks what it prints.
 * The UI only calls services, so these tests cover the whole flow end to end.
 */
class ConsoleUITest {

    /** Runs the UI with the given input lines and returns everything it printed. */
    private String run(boolean withDrivers, String... lines) {
        OrderService orderService = new OrderService(mock(NotificationService.class));
        orderService.setDeliveryPolicy(new DistanceBasedDeliveryPolicy(2.0, 1.0));
        orderService.setMinimumOrderValue(10.0);
        orderService.setMaxDeliveryRadius(20.0);
        if (withDrivers) {
            orderService.addDriver(new BicycleDriver(1, "Ahmad", 1, 1, 15.0));
            orderService.addDriver(new CarDriver(3, "Khaled", 10, 10, 50.0));
            orderService.addDriver(new EVDriver(4, "Sami", 3, 3, 80.0, 45.0));
        }
        orderService.setDriverSelectionStrategy(new NearestAvailableDriverStrategy());

        Restaurant pizza = new Restaurant("R1", "Pizza House", true);
        pizza.setLocation(2, 2);
        pizza.addMenuItem(new MenuItem("M1", "Margherita", 9.0, true));
        pizza.addMenuItem(new MenuItem("M3", "Calzone", 10.0, false));
        Restaurant closed = new Restaurant("R3", "Night Grill", false);
        closed.addMenuItem(new MenuItem("M6", "Chicken", 14.0, true));
        RestaurantCatalogService catalog = new RestaurantCatalogService(Arrays.asList(pizza, closed));

        AuthService auth = new AuthService();
        auth.register(new User("customer", "1234", "CUSTOMER"));
        auth.register(new User("manager", "admin123", "MANAGER"));

        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream((String.join("\n", lines) + "\n").getBytes()));
            System.setOut(new PrintStream(captured));
            new ConsoleUI(auth, catalog, orderService, new CashPaymentService(orderService)).start();
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
        return captured.toString();
    }

    @Test
    void threeFailedLoginsEndTheProgram() {
        String out = run(true, "a", "b", "a", "b", "customer", "wrong");
        assertTrue(out.contains("Invalid username or password."));
        assertTrue(out.contains("Too many failed attempts"));
    }

    @Test
    void customerCompletesAnOrderFromStartToPayment() {
        String out = run(true,
                "customer", "1234", "",   // login, skip email
                "1",                      // browse
                "2", "1",                 // new standard order
                "3", "1", "1", "2",       // restaurant 1, item 1, quantity 2 -> $18
                "4", "4", "3", "5 Oak St", "2",   // delivery details
                "5", "2",                 // peak-hour pricing
                "6",                      // place order
                "7", "25.84",             // pay
                "7", "25.84",             // pay again -> rejected
                "12",                     // show order
                "13",                     // managers only
                "9",                      // assign (nearest) -> Sami
                "8", "2",                 // switch to fastest
                "9",                      // assign again -> Khaled
                "0");
        assertTrue(out.contains("Pizza House"));
        assertTrue(out.contains("Margherita"));
        assertFalse(out.contains("Calzone"));
        assertFalse(out.contains("Night Grill"));
        assertTrue(out.contains("Items total: $18.0"));
        assertTrue(out.contains("Delivery distance: 2.24 km"));
        assertTrue(out.contains("Pricing strategy: PeakHourPricingStrategy"));
        assertTrue(out.contains("Order placed successfully."));
        assertTrue(out.contains("Payment accepted. Status: PAID"));
        assertTrue(out.contains("Payment rejected"));
        assertTrue(out.contains("Payment: PAID"));
        assertTrue(out.contains("Managers only."));
        assertTrue(out.contains("Driver assigned: Sami"));
        assertTrue(out.contains("Using fastest-driver strategy."));
        assertTrue(out.contains("Driver assigned: Khaled"));
        assertTrue(out.contains("Goodbye!"));
    }

    @Test
    void managerCanCloseRestaurantsAndHideItems() {
        String out = run(true,
                "manager", "admin123", "me@example.com",
                "13", "1", "2", "1",   // toggle item availability of restaurant 1, item 1
                "13", "1", "1",        // close restaurant 1
                "13", "9",             // invalid restaurant
                "13", "1", "2", "9",   // invalid item
                "1",                   // browse -> nothing open
                "0");
        assertTrue(out.contains("Margherita is now unavailable."));
        assertTrue(out.contains("Pizza House is now closed."));
        assertTrue(out.contains("Invalid restaurant number."));
        assertTrue(out.contains("Invalid item number."));
        assertTrue(out.contains("No open restaurants right now."));
    }

    @Test
    void menuRejectsBadInputAndRequiresAnOrderFirst() {
        String out = run(true,
                "customer", "1234", "",
                "99", "abc",
                "3", "4", "5", "1",   // pricing option 5 -> choose strategy prompt (normal)
                "6", "7", "9", "10", "11", "12",
                "0");
        assertTrue(out.contains("Invalid option"));
        assertTrue(out.contains("Please enter a valid whole number."));
        assertTrue(out.contains("Create an order first (option 2)."));
        assertTrue(out.contains("Pricing strategy: NormalPricingStrategy"));
    }

    @Test
    void invalidOrderInputsAreReported() {
        String out = run(true,
                "customer", "1234", "",
                "2", "1",
                "6",                    // place empty order
                "7",                    // pay before placing
                "3", "9",               // invalid restaurant
                "3", "1", "9",          // invalid item
                "3", "1", "1", "0",     // quantity 0
                "0");
        assertTrue(out.contains("Order rejected"));
        assertTrue(out.contains("Place the order first (option 6)."));
        assertTrue(out.contains("Invalid restaurant number."));
        assertTrue(out.contains("Invalid item number."));
        assertTrue(out.contains("Quantity must be at least 1."));
    }

    @Test
    void scheduledAndExpressOrdersCancelAndStatusUpdates() {
        String out = run(true,
                "customer", "1234", "",
                "2", "3", "60",                  // scheduled in 60 minutes
                "3", "1", "1", "2",
                "6",                             // place
                "11",                            // cancel (pending)
                "10", "CONFIRMED",               // cannot change cancelled order
                "2", "2",                        // express order
                "3", "1", "1", "2",
                "6",
                "10", "confirmed",               // valid transition
                "10", "DELIVERED",               // invalid jump
                "11",                            // cannot cancel after confirmation
                "5", "3", "5", "4", "5", "1",    // express, promotional, normal pricing
                "0");
        assertTrue(out.contains("Order cancelled."));
        assertTrue(out.contains("Invalid status transition."));
        assertTrue(out.contains("Status updated to CONFIRMED"));
        assertTrue(out.contains("Only pending orders can be cancelled."));
        assertTrue(out.contains("Pricing strategy: ExpressPricingStrategy"));
        assertTrue(out.contains("Pricing strategy: PromotionalPricingStrategy"));
    }

    @Test
    void assigningWithoutDriversReportsNoneAvailable() {
        String out = run(false,
                "customer", "1234", "",
                "2", "1",
                "9",
                "8", "1",           // nearest strategy
                "0");
        assertTrue(out.contains("No eligible driver available."));
        assertTrue(out.contains("Using nearest-driver strategy."));
    }
}