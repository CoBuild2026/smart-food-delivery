package ui;

import domain.BicycleDriver;
import domain.CarDriver;
import domain.EVDriver;
import domain.MenuItem;
import domain.MotorcycleDriver;
import domain.Restaurant;
import domain.User;
import io.github.cdimascio.dotenv.Dotenv;
import service.AuthService;
import service.CashPaymentService;
import service.DistanceBasedDeliveryPolicy;
import service.EmailNotificationService;
import service.EmailService;
import service.NearestAvailableDriverStrategy;
import service.NotificationService;
import service.OrderService;
import service.RestaurantCatalogService;

import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        String demoContact = dotenv.get("TEST_RECIPIENT"); // null when no .env: no restaurant/driver emails

        NotificationService notifier = new EmailNotificationService(new EmailService());
        OrderService orderService = new OrderService(notifier);
        orderService.setDeliveryPolicy(new DistanceBasedDeliveryPolicy(2.0, 1.0)); // $2 + $1 per km
        orderService.setMinimumOrderValue(10.0);
        orderService.setMaxDeliveryRadius(20.0);
        orderService.addDriver(new BicycleDriver(1, "Ahmad", 1.0, 1.0, 15.0));
        orderService.addDriver(new MotorcycleDriver(2, "Omar", 4.0, 4.0, 40.0));
        orderService.addDriver(new CarDriver(3, "Khaled", 10.0, 10.0, 50.0));
        orderService.addDriver(new EVDriver(4, "Sami", 3.0, 3.0, 80.0, 45.0));
        orderService.setDriverSelectionStrategy(new NearestAvailableDriverStrategy());

        Restaurant pizza = new Restaurant("R1", "Pizza House", true);
        pizza.setLocation(2.0, 2.0);
        pizza.addMenuItem(new MenuItem("M1", "Margherita", 9.0, true));
        pizza.addMenuItem(new MenuItem("M2", "Pepperoni", 11.0, true));
        pizza.addMenuItem(new MenuItem("M3", "Calzone", 10.0, false));

        Restaurant burger = new Restaurant("R2", "Burger Stop", true);
        burger.setLocation(6.0, 1.0);
        burger.addMenuItem(new MenuItem("M4", "Cheese Burger", 8.5, true));
        burger.addMenuItem(new MenuItem("M5", "Combo Meal", 12.0, true));

        Restaurant closed = new Restaurant("R3", "Night Grill", false);
        closed.addMenuItem(new MenuItem("M6", "Grilled Chicken", 14.0, true));

        if (demoContact != null && !demoContact.isEmpty()) {
            pizza.setContactAddress(demoContact);
            burger.setContactAddress(demoContact);
            for (domain.Driver d : orderService.getDrivers()) {
                d.setContactAddress(demoContact);
            }
        }
        
        RestaurantCatalogService catalog =
                new RestaurantCatalogService(Arrays.asList(pizza, burger, closed));

        // Demo accounts (US1.1)
        AuthService authService = new AuthService();
        authService.register(new User("customer", "1234", "CUSTOMER"));
        authService.register(new User("manager", "admin123", "MANAGER"));
        System.out.println("Demo logins -> customer/1234  or  manager/admin123");

        new ConsoleUI(authService, catalog, orderService, new CashPaymentService(orderService)).start();
    }
}