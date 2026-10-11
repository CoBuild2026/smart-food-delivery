import domain.MenuItem;
import domain.Order;
import domain.User;
import service.DeliveryPolicy;
import service.FreeOverThresholdPolicy;
import service.OrderService;
import service.StandardDeliveryPolicy;

public class main {
    public static void main(String[] args) {
        System.out.println("=== Testing Smart Food Delivery System (Sprint 2) ===");

        User customer = new User("Jana", "password123", "CUSTOMER");
        OrderService orderService = new OrderService();

        Order order1 = orderService.createOrder(customer);
        System.out.println("\n[Created Order]: " + order1);

        MenuItem burger = new MenuItem("M1", "Burger", 12.50, true);
        MenuItem pizza = new MenuItem("M2", "Pizza", 20.00, true);

        order1.addItem(burger);
        order1.addItem(pizza);

        System.out.println("[Order After Adding Items]: " + order1);

        DeliveryPolicy standardPolicy = new StandardDeliveryPolicy();
        DeliveryPolicy freePolicy = new FreeOverThresholdPolicy(30.0, 5.0);

        double feeStandard = standardPolicy.calculateDeliveryFee(order1);
        double feeFree = freePolicy.calculateDeliveryFee(order1);

        System.out.println("\n--- Delivery Fee Calculation ---");
        System.out.println("Standard Delivery Fee: $" + feeStandard);
        System.out.println("Free Over $30 Policy Fee: $" + feeFree + " (Total Price was: $" + order1.getTotalPrice() + ")");

        System.out.println("\n--- Order Cancellation Test ---");
        boolean cancelled = orderService.cancelOrder(order1.getOrderId());
        System.out.println("Order Cancelled Successfully? " + cancelled);
        System.out.println("[Final Order Status]: " + order1);
    }
}