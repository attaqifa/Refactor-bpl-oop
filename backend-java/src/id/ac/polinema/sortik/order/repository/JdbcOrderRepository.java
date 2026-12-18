package id.ac.polinema.sortik.order.repository;
import id.ac.polinema.sortik.core.AppException;
import id.ac.polinema.sortik.core.Database;
import id.ac.polinema.sortik.order.entity.Order;
import id.ac.polinema.sortik.order.entity.OrderItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

    // Isi dari OrderRepository, semua SQL pesanan ada di sini
    public class JdbcOrderRepository implements OrderRepository {
        // Mengambil pesanan milik satu pembeli
        @Override
        public List<Order> findByUser (long userId) {
            String sql = "SELECT * FROM pesanan WHERE pembeli_id = ? ORDER BY id DESC";
            try (Connection connection = Database.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, userId);
                try (ResultSet rows = statement.executeQuery()) {
                    List<Order> orders = new ArrayList<>();
                    while (rows.next()) {
                        orders.add(Order.fromRow(rows));
                    }
                    return orders;
                }
                
            } catch (SQLException e) {
                throw databaseError(e);
            }
        }
        // Mengambil semua pesanan, untuk staff dan admin
        @Override
        public List<Order> findAll() {
            try (Connection connection = Database.getConnection();
                 PreparedStatement statement = connection.prepareStatement("SELECT * FROM pesanan ORDER BY id DESC");
                 ResultSet rows = statement.executeQuery()) {
                List<Order> orders = new ArrayList<>();
                while (rows.next()) {
                    orders.add(Order.fromRow(rows));
                }
                return orders;
            } catch (SQLException e) {
                throw databaseError(e);
            }
        }

        // Menyimpan pesanan dalam satu transaksi, kalau satu langkah gagal semuanya dibatalkan
        @Override
        public void create(long userId, String cara, String bayar, String alamat, int ongkir, List<OrderItem> items) {
            try (Connection connection = Database.getConnection()) {
                connection.setAutoCommit(false);
                try {
                    // Langkah 1, simpan pesanan dan ambil nomornya
                    long orderId;
                    try (PreparedStatement statement = connection.prepareStatement(
                            "INSERT INTO pesanan (pembeli_id, cara, bayar, alamat, ongkir) VALUES (?, ?, ?, ?, ?) RETURNING id")) {
                        statement.setLong(1, userId);
                        statement.setString(2, cara);
                        statement.setString(3, bayar);
                        statement.setString(4, alamat);
                        statement.setInt(5, ongkir);
                        try (ResultSet row = statement.executeQuery()) {
                            row.next();
                            orderId = row.getLong("id");
                        }
                    }
                    // Langkah 2, simpan tiap barang dan kurangi stoknya
                    for (OrderItem item : items) {
                        execute(connection, "INSERT INTO pesanan_item (pesanan_id, produk_id, jumlah, harga_satuan) VALUES (?, ?, ?, ?)",
                                orderId, item.getProdukId(), item.getJumlah(), item.getHargaSatuan());
                        execute(connection, "UPDATE produk SET stok = stok - ? WHERE id = ?",
                                item.getJumlah(), item.getProdukId());
                    }
                    // Langkah 3, kosongkan keranjang lalu simpan permanen
                    execute(connection, "DELETE FROM keranjang WHERE pengguna_id = ?", userId);
                    connection.commit();
                } catch (SQLException e) {
                    connection.rollback();
                    throw e;
                }
            } catch (SQLException e) {
                throw databaseError(e);
            }
        }

        // Menandai pesanan sudah lunas, hanya kalau statusnya Menunggu
        @Override
        public boolean konfirmasiBayar(long id) {
            return update("UPDATE pesanan SET lunas = true, status = 'Diproses' WHERE id = ? AND status = 'Menunggu'", id);
        }

        // Memajukan status satu tahap, hanya kalau sudah lunas
        @Override
        public boolean majuStatus(long id) {
            return update("UPDATE pesanan SET status = CASE status WHEN 'Diproses' THEN 'Siap' ELSE 'Selesai' END "
                    + "WHERE id = ? AND lunas AND status IN ('Diproses', 'Siap')", id);
        }

        // Method bantuan untuk mengubah satu pesanan
        private boolean update(String sql, long id) {
            try (Connection connection = Database.getConnection()) {
                return execute(connection, sql, id) > 0;
            } catch (SQLException e) {
                throw databaseError(e);
            }
        }

        // Method bantuan untuk mengisi tanda tanya lalu menjalankan SQL
        private int execute(Connection connection, String sql, Object... values) throws SQLException {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                for (int i = 0; i < values.length; i++) {
                    statement.setObject(i + 1, values[i]);
                }
                return statement.executeUpdate();
            }
        }

        private AppException databaseError(SQLException e) {
        return new AppException("Kesalahan database pada pesanan.", e);
    }
}