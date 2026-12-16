package id.ac.polinema.sortik.order.service;

import id.ac.polinema.sortik.catalog.entity.Product;
import id.ac.polinema.sortik.catalog.repository.ProductRepository;
import id.ac.polinema.sortik.core.AppException;
import id.ac.polinema.sortik.order.entity.CartItem;
import id.ac.polinema.sortik.order.entity.OrderItem;
import id.ac.polinema.sortik.order.payment.PaymentMethod;
import java.util.ArrayList;
import id.ac.polinema.sortik.order.delivery.DeliveryMethod;
import id.ac.polinema.sortik.order.entity.Order;
import id.ac.polinema.sortik.order.repository.CartRepository;
import id.ac.polinema.sortik.order.repository.OrderRepository;
import java.util.List;

public class OrderService {
    private static final int ONGKIR_TOKO = 10000;

    private final OrderRepository orders;
    private final CartRepository carts;
    private final ProductRepository products;

    public OrderService(OrderRepository orders, CartRepository carts, ProductRepository products) {
        this.orders = orders;
        this.carts = carts;
        this.products = products;
    }

    public List<Order> findByUser(long userId) {
        return orders.findByUser(userId);
    }

    public List<Order> findAll() {
        return orders.findAll();
    }

    public void checkout(long userId, DeliveryMethod cara, PaymentMethod bayar, String alamat) {
        List<CartItem> isi = carts.findByUser(userId);
        if (isi.isEmpty()) {
            throw new AppException("Keranjang masih kosong.");
        }
        cara.validasiAlamat(alamat);

        List<OrderItem> items = new ArrayList<>();
        for (CartItem item : isi) {
            Product produk = products.findById(item.getProdukId())
                    .orElseThrow(() -> new AppException("Produk tidak ditemukan."));
            if (produk.getStok() < item.getJumlah()) {
                throw new AppException("Stok " + produk.getNama() + " tidak cukup.");
            }
            items.add(new OrderItem(produk.getId(), item.getJumlah(), produk.hargaJual()));
        }
        orders.create(userId, cara.kode(), bayar.label(), alamat, cara.hitungOngkir(ONGKIR_TOKO), items);
    }

    public void konfirmasiBayar(long id) {
        if (!orders.konfirmasiBayar(id)) {
            throw new AppException("Pesanan tidak ada atau bukan berstatus Menunggu.");
        }
    }

    public void majuStatus(long id) {
        if (!orders.majuStatus(id)) {
            throw new AppException("Pesanan tidak ada, belum lunas, atau sudah Selesai.");
        }
    }
}
