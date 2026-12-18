package id.ac.polinema.sortik.order.repository;

import id.ac.polinema.sortik.core.AppException;
import id.ac.polinema.sortik.core.Database;
import id.ac.polinema.sortik.order.entity.CartItem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Isi dari CartRepository, semua SQL keranjang ada di sini
public class JdbcCartRepository implements CartRepository {
    // Mengambil isi keranjang milik satu pengguna
    @Override
    public List<CartItem> findByUser(long userId) {
        String sql = "SELECT produk_id, jumlah FROM keranjang WHERE pengguna_id = ? ORDER BY produk_id";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (ResultSet rows = statement.executeQuery()) {
                List<CartItem> items = new ArrayList<>();
                while (rows.next()) {
                    items.add(CartItem.fromRow(rows));
                }
                return items;
            }
        } catch (SQLException e) {
            throw databaseError(e);
        }
    }

    // Menambah barang, kalau barangnya sudah ada maka jumlahnya ditambah
    @Override
    public void add(long userId, long productId, int quantity) {
        String sql = "INSERT INTO keranjang (pengguna_id, produk_id, jumlah) VALUES (?, ?, ?) "
                + "ON CONFLICT (pengguna_id, produk_id) "
                + "DO UPDATE SET jumlah = keranjang.jumlah + EXCLUDED.jumlah";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setLong(2, productId);
            statement.setInt(3, quantity);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw databaseError(e);
        }
    }

    // Mengubah jumlah barang
    @Override
    public void update(long userId, long productId, int quantity) {
        String sql = "UPDATE keranjang SET jumlah = ? WHERE pengguna_id = ? AND produk_id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, quantity);
            statement.setLong(2, userId);
            statement.setLong(3, productId);
            if (statement.executeUpdate() == 0) {
                throw new AppException("Barang tidak ada di keranjang.");
            }
        } catch (SQLException e) {
            throw databaseError(e);
        }
    }

    // Menghapus barang dari keranjang
    @Override
    public void delete(long userId, long productId) {
        String sql = "DELETE FROM keranjang WHERE pengguna_id = ? AND produk_id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setLong(2, productId);
            if (statement.executeUpdate() == 0) {
                throw new AppException("Barang tidak ada di keranjang.");
            }
        } catch (SQLException e) {
            throw databaseError(e);
        }
    }

    // Mengubah error database menjadi pesan yang mudah dibaca
    private AppException databaseError(SQLException e) {
        return new AppException("Kesalahan database pada keranjang.", e);
    }
}
