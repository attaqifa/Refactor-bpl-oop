package id.ac.polinema.sortik.order.stub;

import id.ac.polinema.sortik.order.entity.Order;
import id.ac.polinema.sortik.order.entity.OrderItem;
import id.ac.polinema.sortik.order.repository.OrderRepository;

import java.util.ArrayList;
import java.util.List;

// Pesanan disimpan di memori, tanpa database. Dipakai untuk demo QRIS karena
// kolom "bayar" di database hanya menerima dua nilai.
public class StubOrderRepository implements OrderRepository {
    private final List<Order> orders = new ArrayList<>();
    private long nextId = 1;

    @Override
    public List<Order> findByUser(long userId) {
        List<Order> result = new ArrayList<>();
        for (Order order : orders) {
            if (order.getPembeliId() == userId) {
                result.add(order);
            }
        }
        return result;
    }

    @Override
    public List<Order> findAll() {
        return new ArrayList<>(orders);
    }

    @Override
    public void create(long userId, String cara, String bayar, String alamat, int ongkir, List<OrderItem> items) {
        orders.add(new Order(nextId++, userId, cara, bayar, alamat, ongkir, "Menunggu", false));
    }

    @Override
    public boolean konfirmasiBayar(long id) {
        for (int i = 0; i < orders.size(); i++) {
            Order order = orders.get(i);
            if (order.getId() == id && order.getStatus().equals("Menunggu")) {
                orders.set(i, copy(order, "Diproses", true));
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean majuStatus(long id) {
        for (int i = 0; i < orders.size(); i++) {
            Order order = orders.get(i);
            if (order.getId() == id && order.isLunas() && !order.getStatus().equals("Selesai")) {
                String next = order.getStatus().equals("Diproses") ? "Siap" : "Selesai";
                orders.set(i, copy(order, next, true));
                return true;
            }
        }
        return false;
    }

    private Order copy(Order order, String status, boolean lunas) {
        return new Order(order.getId(), order.getPembeliId(), order.getCara(), order.getBayar(),
                order.getAlamat(), order.getOngkir(), status, lunas);
    }
}
