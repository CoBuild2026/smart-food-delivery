package UI;

import domain.MenuItem;
import domain.Order;
import domain.Restaurant;
import domain.User;
import service.AuthService;
import service.OrderService;
import service.RestaurantCatalogService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

/**
 * Console user interface. It only calls the services and contains no business logic.
 */
public class ConsoleUI {

    private final AuthService authService;
    private final RestaurantCatalogService catalogService;
    private final OrderService orderService;
    private final Scanner scanner = new Scanner(System.in);

    private User currentUser;
    private Order currentOrder;

    public ConsoleUI(AuthService authService,
                     RestaurantCatalogService catalogService,
                     OrderService orderService) {
        this.authService = authService;
        this.catalogService = catalogService;
        this.orderService = orderService;
    }

    public void start() {
        System.out.println("=== SMART FOOD DELIVERY SYSTEM ===");
        if (!login()) {
            System.out.println("Too many failed attempts. Goodbye!");
            return;
        }

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Your choice: ");
            switch (choice) {
                case 1: browseRestaurants(); break;
                case 2: startNewOrder(); break;
                case 3: addItemToOrder(); break;
                case 4: setDeliveryDistance(); break;
                case 5: placeOrder(); break;
                case 6: assignDriver(); break;
                case 7: updateStatus(); break;
                case 8: cancelOrder(); break;
                case 9: showCurrentOrder(); break;
                case 0:
                    running = false;
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option. Enter a number from 0 to 9.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n----------------------------------------");
        System.out.println("Logged in as: " + currentUser.getUsername());
        System.out.println("1. Browse restaurants & menus");
        System.out.println("2. Start a new order");
        System.out.println("3. Add item to current order");
        System.out.println("4. Set delivery distance");
        System.out.println("5. Place order (shows total with delivery fee)");
        System.out.println("6. Assign driver");
        System.out.println("7. Update order status");
        System.out.println("8. Cancel order");
        System.out.println("9. Show current order");
        System.out.println("0. Exit");
        System.out.println("----------------------------------------");
    }

    // ---------- Login (US1.1) ----------

    private boolean login() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            System.out.print("Username: ");
            String username = scanner.nextLine().trim();
            System.out.print("Password: ");
            String password = scanner.nextLine().trim();

            User user = authService.login(username, password);
            if (user != null) {
                currentUser = user;
                System.out.println("Login successful. Welcome, " + user.getUsername() + "!");
                askForEmail();
                return true;
            }
            System.out.println("Invalid username or password.");
        }
        return false;
    }

    private void askForEmail() {
        if (currentUser.getEmail() == null || currentUser.getEmail().isEmpty()) {
            System.out.print("Email for notifications (press Enter to skip): ");
            String email = scanner.nextLine().trim();
            if (!email.isEmpty()) {
                currentUser.setEmail(email);
            }
        }
    }

    // ---------- Browse (US1.2, US1.3) ----------

    private void browseRestaurants() {
        List<Restaurant> restaurants = catalogService.getAvailableRestaurants();
        if (restaurants.isEmpty()) {
            System.out.println("No open restaurants right now.");
            return;
        }
        for (Restaurant r : restaurants) {
            System.out.println("\n" + r.getName() + " (" + r.getId() + ")");
            for (MenuItem item : catalogService.getAvailableMenuItems(r)) {
                System.out.printf("   - %s: $%.2f%n", item.getName(), item.getPrice());
            }
        }
    }

    // ---------- Orders ----------

    private void startNewOrder() {
        System.out.println("Order type: 1) Standard  2) Express  3) Scheduled");
        int type = readInt("Choose type: ");
        switch (type) {
            case 2:
                currentOrder = orderService.createOrder("EXPRESS", currentUser, null);
                break;
            case 3:
                int minutes = readInt("Deliver in how many minutes from now? ");
                currentOrder = orderService.createOrder("SCHEDULED", currentUser,
                        LocalDateTime.now().plusMinutes(minutes));
                break;
            default:
                currentOrder = orderService.createOrder("STANDARD", currentUser, null);
        }
        System.out.println("Created: " + currentOrder);
    }

    private void addItemToOrder() {
        if (!requireOrder()) {
            return;
        }
        List<Restaurant> restaurants = catalogService.getAvailableRestaurants();
        if (restaurants.isEmpty()) {
            System.out.println("No open restaurants right now.");
            return;
        }

        System.out.println("Choose a restaurant:");
        for (int i = 0; i < restaurants.size(); i++) {
            System.out.println((i + 1) + ". " + restaurants.get(i).getName());
        }
        int r = readInt("Restaurant number: ");
        if (r < 1 || r > restaurants.size()) {
            System.out.println("Invalid restaurant number.");
            return;
        }

        List<MenuItem> items = catalogService.getAvailableMenuItems(restaurants.get(r - 1));
        if (items.isEmpty()) {
            System.out.println("This restaurant has no available items.");
            return;
        }
        System.out.println("Choose an item:");
        for (int i = 0; i < items.size(); i++) {
            System.out.printf("%d. %s ($%.2f)%n", i + 1, items.get(i).getName(), items.get(i).getPrice());
        }
        int m = readInt("Item number: ");
        if (m < 1 || m > items.size()) {
            System.out.println("Invalid item number.");
            return;
        }

        int quantity = readInt("Quantity: ");
        if (quantity < 1) {
            System.out.println("Quantity must be at least 1.");
            return;
        }
        for (int i = 0; i < quantity; i++) {
            currentOrder.addItem(items.get(m - 1));
        }
        System.out.println("Added. Items total: $" + currentOrder.getTotalPrice());
    }

    private void setDeliveryDistance() {
        if (!requireOrder()) {
            return;
        }
        double distance = readDouble("Delivery distance in km: ");
        if (distance < 0) {
            System.out.println("Distance cannot be negative.");
            return;
        }
        currentOrder.setDeliveryDistance(distance);
        System.out.println("Distance set to " + currentOrder.getDeliveryDistance() + " km.");
    }

    private void placeOrder() {
        if (!requireOrder()) {
            return;
        }
        boolean placed = orderService.placeOrder(currentOrder);
        if (placed) {
            System.out.println("Order placed successfully.");
            System.out.println(currentOrder);
        } else {
            System.out.println("Order rejected (empty order, unavailable item, "
                    + "below minimum order value, or invalid scheduled time).");
        }
    }

    private void assignDriver() {
        if (!requireOrder()) {
            return;
        }
        boolean assigned = orderService.assignDriverToOrder(currentOrder.getOrderId());
        if (assigned && currentOrder.getAssignedDriver() != null) {
            System.out.println("Driver assigned: " + currentOrder.getAssignedDriver().getName());
        } else {
            System.out.println("No eligible driver available.");
        }
    }

    private void updateStatus() {
        if (!requireOrder()) {
            return;
        }
        System.out.println("Current status: " + currentOrder.getStatus());
        System.out.println("Next status options: CONFIRMED, PREPARING, READY, OUT_FOR_DELIVERY, DELIVERED");
        System.out.print("New status: ");
        String status = scanner.nextLine().trim().toUpperCase();

        boolean updated = orderService.updateOrderStatus(currentOrder.getOrderId(), status);
        if (updated) {
            System.out.println("Status updated to " + currentOrder.getStatus());
        } else {
            System.out.println("Invalid status transition.");
        }
    }

    private void cancelOrder() {
        if (!requireOrder()) {
            return;
        }
        boolean cancelled = orderService.cancelOrder(currentOrder.getOrderId());
        System.out.println(cancelled ? "Order cancelled." : "Only pending orders can be cancelled.");
    }

    private void showCurrentOrder() {
        if (requireOrder()) {
            System.out.println(currentOrder);
        }
    }

    // ---------- Helpers ----------

    private boolean requireOrder() {
        if (currentOrder == null) {
            System.out.println("Create an order first (option 2).");
            return false;
        }
        return true;
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}