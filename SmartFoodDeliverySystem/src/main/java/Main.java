import domain.BicycleDriver;
import domain.CarDriver;
import domain.Driver;
import domain.MenuItem;
import domain.Order;
import domain.User;
import io.github.cdimascio.dotenv.Dotenv;
import service.DeliveryPolicy;
import service.EmailNotificationService;
import service.EmailService;
import service.FreeOverThresholdPolicy;
import service.NearestAvailableDriverStrategy;
import service.NotificationService;
import service.OrderService;
import service.StandardDeliveryPolicy;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Testing Smart Food Delivery System (Sprint 5 & Email Integration) ===");

        // قراءة ملف .env (الإيميل والباسورد وإيميل المستلم)
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        String recipient = dotenv.get("TEST_RECIPIENT", "demo@example.com");

        // خدمة الإيميل الحقيقية مربوطة بخدمة الإشعارات
        EmailService emailService = new EmailService();
        NotificationService emailNotificationService = new EmailNotificationService(emailService);

        // OrderService بيسجل الـ Observer تلقائياً
        OrderService orderService = new OrderService(emailNotificationService);

        // الزبون بإيميل المستلم (من .env)
        User customer = new User("Sujood", "password123", "CUSTOMER", recipient);
        Order order1 = orderService.createOrder(customer);
        System.out.println("\n[Created Order]: " + order1);

        // إضافة عناصر للطلب
        MenuItem burger = new MenuItem("M1", "Burger", 12.50, true);
        MenuItem pizza = new MenuItem("M2", "Pizza", 20.00, true);

        order1.addItem(burger);
        order1.addItem(pizza);

        System.out.println("[Order After Adding Items]: " + order1);

        // سياسات التوصيل
        DeliveryPolicy standardPolicy = new StandardDeliveryPolicy();
        DeliveryPolicy freePolicy = new FreeOverThresholdPolicy(30.0, 5.0);

        double feeStandard = standardPolicy.calculateDeliveryFee(order1);
        double feeFree = freePolicy.calculateDeliveryFee(order1);

        System.out.println("\n--- Delivery Fee Calculation ---");
        System.out.println("Standard Delivery Fee: $" + feeStandard);
        System.out.println("Free Over $30 Policy Fee: $" + feeFree
                + " (Total Price was: $" + order1.getTotalPrice() + ")");

        // تعيين سائق بالـ Strategy (أقرب سائق)
        System.out.println("\n--- Driver Assignment Test (Sprint 5) ---");

        Driver driver1 = new BicycleDriver(1, "Ahmad", 1.0, 1.0);
        Driver driver2 = new CarDriver(2, "Khaled", 10.0, 10.0);

        orderService.addDriver(driver1);
        orderService.addDriver(driver2);

        orderService.setDriverSelectionStrategy(new NearestAvailableDriverStrategy());

        boolean driverAssigned = orderService.assignDriverToOrder(order1.getOrderId());
        System.out.println("Driver Assigned Successfully? " + driverAssigned);

        // تحديث الحالة بالترتيب الصحيح، وكل تحديث بيبعث إيميل عن طريق الـ Observer
        System.out.println("\n--- Status Updates & Email Notifications Test ---");
        int id = order1.getOrderId();
        orderService.updateOrderStatus(id, "CONFIRMED");
        orderService.updateOrderStatus(id, "PREPARING");
        orderService.updateOrderStatus(id, "READY");
        orderService.updateOrderStatus(id, "OUT_FOR_DELIVERY");
        orderService.updateOrderStatus(id, "DELIVERED");
        System.out.println("[Order After Delivery]: " + order1);

        // اختبار الإلغاء على طلب جديد (PENDING)
        System.out.println("\n--- Order Cancellation Test ---");
        Order order2 = orderService.createOrder(customer);
        order2.addItem(burger);
        boolean cancelled = orderService.cancelOrder(order2.getOrderId());
        System.out.println("Pending Order Cancelled Successfully? " + cancelled);

        // محاولة إلغاء طلب تم توصيله 
        boolean cancelledDelivered = orderService.cancelOrder(order1.getOrderId());
        System.out.println("Delivered Order Cancelled? " + cancelledDelivered);
        System.out.println("[Final Order 2 Status]: " + order2);
    }
}