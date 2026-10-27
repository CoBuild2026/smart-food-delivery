import domain.BicycleDriver;
import domain.CarDriver;
import domain.Driver;
import domain.MenuItem;
import domain.Order;
import domain.User;
import service.DeliveryPolicy;
import service.FreeOverThresholdPolicy;
import service.NearestAvailableDriverStrategy;
import service.NotificationService;
import service.OrderService;
import service.StandardDeliveryPolicy;

public class Main {
    public static void main(String[] args) { 
        System.out.println("=== Testing Smart Food Delivery System (Sprint 5 Integration) ===");

        // 1. إنشاء خدمة الإشعارات وخدمة الطلبات
        NotificationService notificationService = (username, message) -> 
            System.out.println("[NOTIFICATION to " + username + "]: " + message);

        OrderService orderService = new OrderService(notificationService);

        // 2. إنشاء المستخدم والطلب
        User customer = new User("Jana", "password123", "CUSTOMER");
        Order order1 = orderService.createOrder(customer);
        System.out.println("\n[Created Order]: " + order1);

        MenuItem burger = new MenuItem("M1", "Burger", 12.50, true);
        MenuItem pizza = new MenuItem("M2", "Pizza", 20.00, true);

        order1.addItem(burger);
        order1.addItem(pizza);

        System.out.println("[Order After Adding Items]: " + order1);

        // 3. حساب سياسات التوصيل
        DeliveryPolicy standardPolicy = new StandardDeliveryPolicy();
        DeliveryPolicy freePolicy = new FreeOverThresholdPolicy(30.0, 5.0);

        double feeStandard = standardPolicy.calculateDeliveryFee(order1);
        double feeFree = freePolicy.calculateDeliveryFee(order1);

        System.out.println("\n--- Delivery Fee Calculation ---");
        System.out.println("Standard Delivery Fee: $" + feeStandard);
        System.out.println("Free Over $30 Policy Fee: $" + feeFree + " (Total Price was: $" + order1.getTotalPrice() + ")");

        // 4. اختبار إضافة السائق وتعيينه (Sprint 5 Polymorphism & Strategy)
        System.out.println("\n--- Driver Assignment Test (Sprint 5) ---");
        
        // استخدام أحد Subclasses المحددة في Sprint 5 بدلاً من Abstract Driver
        Driver driver1 = new BicycleDriver(1, "Ahmad", 1.0, 1.0);
        Driver driver2 = new CarDriver(2, "Khaled", 10.0, 10.0);
        
        orderService.addDriver(driver1);
        orderService.addDriver(driver2);

        // تعيين استراتيجية اختيار السائقين الجديدة
        orderService.setDriverSelectionStrategy(new NearestAvailableDriverStrategy());

        boolean driverAssigned = orderService.assignDriverToOrder(order1.getOrderId());
        System.out.println("Driver Assigned Successfully? " + driverAssigned);

        // 5. اختبار تغيير حالة الطلب والإشعارات
        System.out.println("\n--- Status Updates & Notifications Test ---");
        orderService.updateOrderStatus(order1.getOrderId(), "CONFIRMED");
        orderService.updateOrderStatus(order1.getOrderId(), "OUT_FOR_DELIVERY");

        // 6. اختبار إلغاء الطلب
        System.out.println("\n--- Order Cancellation Test ---");
        boolean cancelled = orderService.cancelOrder(order1.getOrderId());
        System.out.println("Order Cancelled Successfully? " + cancelled);
        System.out.println("[Final Order Status]: " + order1);
    }
}