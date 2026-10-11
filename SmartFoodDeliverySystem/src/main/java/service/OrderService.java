package service;

import domain.Order;
import domain.User;
import java.util.ArrayList;
import java.util.List;

public class OrderService {
    private List<Order> orders;

    public OrderService() {
        this.orders = new ArrayList<>();
    }

    public Order createOrder(User customer) {
        Order newOrder = new Order(customer);
        orders.add(newOrder);
        return newOrder;
    }

    public boolean cancelOrder(int orderId) {
        Order order = findOrderById(orderId);
        if (order != null) {
            return order.cancelOrder();
        }
        System.out.println("Order with ID " + orderId + " not found.");
        return false;
    }

    public Order findOrderById(int orderId) {
        for (Order o : orders) {
            if (o.getOrderId() == orderId) {
                return o;
            }
        }
        return null;
    }

    public List<Order> getOrdersByCustomer(User customer) {
        List<Order> customerOrders = new ArrayList<>();
        for (Order o : orders) {
            if (o.getCustomer().getUsername().equals(customer.getUsername())) {
                customerOrders.add(o);
            }
        }
        return customerOrders;
    }

    public List<Order> getAllOrders() {
        return orders;
    }
}