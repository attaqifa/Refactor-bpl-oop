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

// Aturan bisnis untuk pesanan
public class OrderService {
    private static final int ONGKIR_TOKO = 10000;

    private final OrderRepository orders;
    private final CartRepository carts;
    private final ProductRepository products;

    // Repository dikirim dari Main lewat constructor
    public OrderService(OrderRepository orders, CartRepository carts, ProductRepository products) {
        this.orders = orders;
        this.carts = carts;
        this.products = products;
    }

    // Mengambil pesanan milik satu pembeli
    public List<Order> findByUser(long userId) {
        return orders.findByUser(userId);
    }

    // Mengambil semua pesanan, untuk staff dan admin
    public List<Order> findAll() {
        return orders.findAll();
    }

    // Mengubah isi keranjang menjadi pesanan
    public void checkout(long userId, DeliveryMethod cara, PaymentMethod bayar, String alamat) {
        // Keranjang tidak boleh kosong dan alamat harus sesuai cara pengiriman
        List<CartItem> isi = carts.findByUser(userId);
        if (isi.isEmpty()) {
            throw new AppException("Keranjang masih kosong.");
        }
        cara.validasiAlamat(alamat);

        // Cek stok tiap barang dan catat harganya
        List<OrderItem> items = new ArrayList<>();
        for (CartItem item : isi) {
            Product produk = products.findById(item.getProdukId())
                    .orElseThrow(() -> new AppException("Produk tidak ditemukan."));
            if (produk.getStok() < item.getJumlah()) {
                throw new AppException("Stok " + produk.getNama() + " tidak cukup.");
            }
            items.add(new OrderItem(produk.getId(), item.getJumlah(), produk.hargaJual()));
        }
        // Simpan pesanan lewat repository
        orders.create(userId, cara.kode(), bayar.label(), alamat, cara.hitungOngkir(ONGKIR_TOKO), items);
    }

    // Menandai pesanan sudah lunas, error kalau tidak bisa
    public void konfirmasiBayar(long id) {
        if (!orders.konfirmasiBayar(id)) {
            throw new AppException("Pesanan tidak ada atau bukan berstatus Menunggu.");
        }
    }

    // Memajukan status satu tahap, error kalau tidak bisa
    public void majuStatus(long id) {
        if (!orders.majuStatus(id)) {
            throw new AppException("Pesanan tidak ada, belum lunas, atau sudah Selesai.");
        }
    }
}
