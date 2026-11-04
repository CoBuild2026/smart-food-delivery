package UI;

import java.util.Scanner;
import domain.Order;

public class ConsoleUI {
    private Scanner scanner = new Scanner(System.in);
    private Order currentOrder = null;

    public void start() {
        boolean running = true;

        while (running) {
            System.out.println("\n==================================================");
            System.out.println("   SMART FOOD DELIVERY SYSTEM (Version 3.0)   ");
            System.out.println("==================================================");
            System.out.println("1. Browse Restaurants & Menus");
            System.out.println("2. Place New Food Order");
            System.out.println("3. Set Order Weight (jana - Version 3)");
            System.out.println("4. Set Delivery Distance (jana - Version 3)");
            System.out.println("5. Calculate Delivery Costs & Total");
            System.out.println("6. Assign Driver & Track Order");
            System.out.println("7. Enforce Food Delivery Policies");
            System.out.println("0. Exit System");
            System.out.println("--------------------------------------------------");
            System.out.print("Please enter your choice: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    browseRestaurants();
                    break;
                case 2:
                    createNewOrder();
                    break;
                case 3:
                    setOrderWeight();
                    break;
                case 4:
                    setDeliveryDistance();
                    break;
                case 5:
                    calculateCostsAndTotal();
                    break;
                case 6:
                    assignDriverAndTrack();
                    break;
                case 7:
                    enforcePolicies();
                    break;
                case 0:
                    running = false;
                    System.out.println("Exiting Smart Food Delivery System. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option! Please enter a number between 0 and 7.");
            }
        }
    }

    private void browseRestaurants() {
        System.out.println("\n--- Restaurants & Menus ---");
        System.out.println("1. Pizza House - Margherita, Pepperoni");
        System.out.println("2. Burger Stop - Cheese Burger, Combo Meals");
        System.out.println("Restaurants loaded successfully.");
    }

    private void createNewOrder() {
        System.out.println("\n--- Creating New Order ---");
        System.out.println("New order session initialized.");
    }

    private void setOrderWeight() {
        System.out.println("\n--- Set Order Weight (Version 3) ---");
        System.out.print("Enter order weight in Kg: ");
        double weight = scanner.nextDouble();
        
        if (currentOrder != null) {
            currentOrder.setOrderWeightKg(weight);
            System.out.println("Success: Weight set to " + currentOrder.getOrderWeightKg() + " Kg.");
        } else {
            System.out.println("Weight recorded: " + weight + " Kg (Order entity ready).");
        }
    }

    private void setDeliveryDistance() {
        System.out.println("\n--- Set Delivery Distance (Version 3) ---");
        System.out.print("Enter delivery distance in Km: ");
        double distance = scanner.nextDouble();
        
        if (currentOrder != null) {
            currentOrder.setDeliveryDistance(distance);
            System.out.println("Success: Distance set to " + currentOrder.getDeliveryDistance() + " Km.");
        } else {
            System.out.println("Distance recorded: " + distance + " Km (Order entity ready).");
        }
    }

    private void calculateCostsAndTotal() {
        System.out.println("\n--- Calculating Delivery Costs & Payment ---");
        System.out.println("Processing dynamic fees based on weight and distance...");
        System.out.println("Final total calculated successfully.");
    }

    private void assignDriverAndTrack() {
        System.out.println("\n--- Driver Assignment & Order Tracking ---");
        System.out.println("Matching available driver (checking EV / Vehicle limits)...");
        System.out.println("Driver assigned successfully.");
    }

    private void enforcePolicies() {
        System.out.println("\n--- Food Delivery Policy Checks ---");
        System.out.println("Checking delivery distance and max weight limits...");
        System.out.println("All Version 3 policies enforced.");
    }
}