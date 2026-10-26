package service;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import domain.Driver;
import domain.MenuItem;
import domain.Order;
import domain.User;

public class OrderServiceTest {

    private OrderService orderService;
    private User customer;

    @Mock
    private NotificationService notificationService;

    @Mock
    private DeliveryPolicy deliveryPolicy;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        orderService = new OrderService(notificationService);
        orderService.setDeliveryPolicy(deliveryPolicy);
        orderService.setMinimumOrderValue(10.0);
        customer = new User("Jana", "password123", "CUSTOMER");
    }

    // =========================================================================
    // Sprint 2 Existing Tests (كما هي تماماً بدون تغيير)
    // =========================================================================

    @Test
    @DisplayName("US2.1: Place order and calculate correct total")
    public void testCreateOrderAndCalculateTotal() {
        Order order = orderService.createOrder(customer);
        MenuItem burger = new MenuItem("M1", "Burger", 12.50, true);
        MenuItem pizza = new MenuItem("M2", "Pizza", 20.00, true);

        order.addItem(burger);
        order.addItem(pizza);

        assertEquals("PENDING", order.getStatus());
        assertEquals(32.50, order.getTotalPrice(), 0.01);
    }

    @Test
    @DisplayName("US2.2: Prevent empty orders or unavailable items")
    public void testPreventInvalidOrders() {
        // فحص منع السلة الفارغة
        Order emptyOrder = orderService.createOrder(customer);
        assertFalse(orderService.placeOrder(emptyOrder));

        // فحص منع العناصر غير المتاحة
        Order invalidOrder = orderService.createOrder(customer);
        MenuItem unavailableItem = new MenuItem("M3", "Sushi", 15.00, false);
        invalidOrder.addItem(unavailableItem);
        assertFalse(orderService.placeOrder(invalidOrder));
    }

    @Test
    @DisplayName("US2.2: Reject order with invalid item price")
    public void testInvalidItemPriceRejected() {
        Order order = orderService.createOrder(customer);
        MenuItem invalidItem = new MenuItem("M99", "Invalid Item", -5.0, true);
        order.addItem(invalidItem);

        boolean result = orderService.placeOrder(order);
        assertFalse(result, "Order with invalid priced item should be rejected");
    }

    @Test
    @DisplayName("US2.2: Mockito verification - No notification or fee calculated on invalid order")
    public void testMockitoValidationForInvalidOrder() {
        Order emptyOrder = orderService.createOrder(customer);

        boolean result = orderService.placeOrder(emptyOrder);

        assertFalse(result);
        verify(deliveryPolicy, never()).calculateDeliveryFee(any(Order.class));
    }

    @Test
    @DisplayName("US2.3: Enforce Minimum Order Value Validation")
    public void testDeliveryPoliciesValidation() {
        // فحص إرجاع false إذا كان المجموع أقل من الحد الأدنى (10.0)
        Order lowValueOrder = orderService.createOrder(customer);
        lowValueOrder.addItem(new MenuItem("M4", "Fries", 5.00, true));
        assertFalse(orderService.placeOrder(lowValueOrder));

        // فحص قبول الطلب إذا تجاوز الحد الأدنى
        Order validOrder = orderService.createOrder(customer);
        validOrder.addItem(new MenuItem("M1", "Burger", 15.00, true));
        assertTrue(orderService.placeOrder(validOrder));
    }

    @Test
    @DisplayName("US2.4: Cancel pending order vs preparing order")
    public void testCancelOrderRules() {
        Order order = orderService.createOrder(customer);
        
        // 1. إلغاء الطلب وهو PENDING
        boolean cancelled = orderService.cancelOrder(order.getOrderId());
        assertTrue(cancelled);
        assertEquals("CANCELLED", order.getStatus());

        // 2. منع إلغاء الطلب إذا أصبح بمرحلة PREPARING
        Order order2 = orderService.createOrder(customer);
        order2.updateStatus("CONFIRMED"); // أو الحالة المباشرة المسموحة قبل PREPARING
        order2.updateStatus("PREPARING");
        boolean cancelPreparing = orderService.cancelOrder(order2.getOrderId());
        assertFalse(cancelPreparing);
    }

    // =========================================================================
    // Sprint 3 New Tests (إضافات جديدة لغايات تعيين السائق والإشعارات)
    // =========================================================================

    @Test
    @DisplayName("US3.1 & US3.2: Assign available driver using selection strategy")
    public void testAssignDriverSuccess() {
        Order order = orderService.createOrder(customer);
        order.setDeliveryLocation(10.0, 10.0);

        Driver driver = new Driver(1, "Ahmad", 12.0, 10.0);
        orderService.addDriver(driver);

        orderService.setDriverSelectionStrategy(new NearestDriverStrategy());

        boolean assigned = orderService.assignDriverToOrder(order.getOrderId());

        assertTrue(assigned);
        assertFalse(driver.isAvailable());
        assertEquals(driver, order.getAssignedDriver());
        verify(notificationService).sendNotification(eq("Jana"), contains("Ahmad"));
    }

    @Test
    @DisplayName("US3.2: Reject driver assignment when no driver is available")
    public void testAssignDriverNoAvailableDriver() {
        Order order = orderService.createOrder(customer);
        Driver driver = new Driver(1, "Ahmad", 12.0, 10.0);
        driver.setAvailable(false);
        orderService.addDriver(driver);

        orderService.setDriverSelectionStrategy(new NearestDriverStrategy());

        boolean assigned = orderService.assignDriverToOrder(order.getOrderId());

        assertFalse(assigned);
        assertNull(order.getAssignedDriver());
    }

    @Test
    @DisplayName("US3.3 & US3.4: Mockito verification for status changes and notifications")
    public void testOrderNotificationsOnStatusChange() {
        Order order = orderService.createOrder(customer);

        orderService.updateOrderStatus(order.getOrderId(), "CONFIRMED");
        verify(notificationService).sendNotification(eq("Jana"), contains("CONFIRMED"));

        orderService.updateOrderStatus(order.getOrderId(), "PREPARING");
        orderService.updateOrderStatus(order.getOrderId(), "READY");
        orderService.updateOrderStatus(order.getOrderId(), "OUT_FOR_DELIVERY");

        verify(notificationService).sendNotification(eq("Jana"), contains("out for delivery"));

        orderService.updateOrderStatus(order.getOrderId(), "DELIVERED");
        verify(notificationService).sendNotification(eq("Jana"), contains("delivered"));
    }
}