package UI;

import domain.BicycleDriver;
import domain.CarDriver;
import domain.MenuItem;
import domain.Restaurant;
import io.github.cdimascio.dotenv.Dotenv;
import service.AuthService;
import service.EmailNotificationService;
import service.EmailService;
import service.NearestAvailableDriverStrategy;
import service.NotificationService;
import service.OrderService;
import service.RestaurantCatalogService;
import service.StandardDeliveryPolicy;

import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        Dotenv.configure().ignoreIfMissing().load();

        NotificationService notifier = new EmailNotificationService(new EmailService());
        OrderService orderService = new OrderService(notifier);
        orderService.setDeliveryPolicy(new StandardDeliveryPolicy());
        orderService.setMinimumOrderValue(10.0);
        orderService.addDriver(new BicycleDriver(1, "Ahmad", 1.0, 1.0));
        orderService.addDriver(new CarDriver(2, "Khaled", 10.0, 10.0));
        orderService.setDriverSelectionStrategy(new NearestAvailableDriverStrategy());

        Restaurant pizza = new Restaurant("R1", "Pizza House", true);
        pizza.addMenuItem(new MenuItem("M1", "Margherita", 9.0, true));
        pizza.addMenuItem(new MenuItem("M2", "Pepperoni", 11.0, true));
        pizza.addMenuItem(new MenuItem("M3", "Calzone", 10.0, false));

        Restaurant burger = new Restaurant("R2", "Burger Stop", true);
        burger.addMenuItem(new MenuItem("M4", "Cheese Burger", 8.5, true));
        burger.addMenuItem(new MenuItem("M5", "Combo Meal", 12.0, true));

        Restaurant closed = new Restaurant("R3", "Night Grill", false);
        closed.addMenuItem(new MenuItem("M6", "Grilled Chicken", 14.0, true));

        RestaurantCatalogService catalog =
                new RestaurantCatalogService(Arrays.asList(pizza, burger, closed));

        AuthService authService = new AuthService();

        new ConsoleUI(authService, catalog, orderService).start();
    }
}