package id.ac.polinema.sortik.order.service;

import id.ac.polinema.sortik.catalog.entity.Product;
import id.ac.polinema.sortik.catalog.repository.ProductRepository;
import id.ac.polinema.sortik.core.AppException;
import id.ac.polinema.sortik.order.entity.CartItem;
import id.ac.polinema.sortik.order.repository.CartRepository;
import java.util.List;

// Aturan bisnis untuk keranjang
public class CartService {
    private final CartRepository carts;
    private final ProductRepository products;

    // Repository dikirim dari Main lewat constructor
    public CartService(CartRepository carts, ProductRepository products) {
        this.carts = carts;
        this.products = products;
    }

    // Mengambil isi keranjang milik satu pengguna
    public List<CartItem> findByUser(long userId) {
        return carts.findByUser(userId);
    }

    // Menambah barang, jumlahnya tidak boleh melebihi stok
    public void add(long userId, long productId, int quantity) {
        if (quantity < 1) {
            throw new AppException("Jumlah minimal 1.");
        }
        Product product = products.findById(productId).orElseThrow(() -> new AppException("Barang tidak ditemukan."));
        int inCart = 0;
        for (CartItem item : carts.findByUser(userId)) {
            if (item.getProdukId() == productId) {
                inCart = item.getJumlah();
            }
        }
        if (inCart + quantity > product.getStok()) {
            throw new AppException("Stok tidak mencukupi");
        }
        carts.add(userId, productId, quantity);
    }

    // Mengubah jumlah barang, kalau 0 maka barang dihapus
    public void update(long userId, long productId, int quantity) {
        if (quantity < 0) {
            throw new AppException("Jumlah tidak boleh negatif");
        }
        if (quantity == 0) {
            delete(userId, productId);
            return;
        }
        Product product = products.findById(productId).orElseThrow(() -> new AppException("Barang tidak ditemukan."));
        if (quantity > product.getStok()) {
            throw new AppException("Stok tidak mencukupi.");
        }
        carts.update(userId, productId, quantity);
    }

    // Menghapus barang dari keranjang
    public void delete(long userId, long productId) {
        carts.delete(userId, productId);
    }
}
