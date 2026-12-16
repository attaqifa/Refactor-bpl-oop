package id.ac.polinema.sortik.order.repository;
import id.ac.polinema.sortik.order.entity.Order;
import java.util.List;
public interface OrderRepository {
    List<Order> findByUser(long userId);
}
