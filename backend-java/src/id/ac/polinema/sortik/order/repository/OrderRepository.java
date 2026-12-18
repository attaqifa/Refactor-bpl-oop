package id.ac.polinema.sortik.order.repository;
import id.ac.polinema.sortik.order.entity.Order;
import id.ac.polinema.sortik.order.entity.OrderItem;
import java.util.List;
// Daftar method untuk mengakses data pesanan, tanpa isi
public interface OrderRepository {
    List<Order> findByUser(long userId);
    List<Order> findAll();
    void create(long userId, String cara, String bayar, String alamat, int ongkir, List<OrderItem> items);
    boolean konfirmasiBayar(long id);
    boolean majuStatus(long id);
}
