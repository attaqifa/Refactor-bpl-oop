package id.ac.polinema.sortik.order.repository;

import id.ac.polinema.sortik.order.entity.CartItem;
import java.util.List;
public interface CartRepository {
    List<CartItem> findByUser(long userId);

    void add(long userId, long productId, int quantity);
    void update(long userId, long productId, int quantity);
    void delete(long userId, long productId);
}
