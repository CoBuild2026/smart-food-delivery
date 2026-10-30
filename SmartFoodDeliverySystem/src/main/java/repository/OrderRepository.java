package repository;

import domain.Order;
import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    void save(Order order);
    Optional<Order> findById(int orderId);
    List<Order> findAll();
}