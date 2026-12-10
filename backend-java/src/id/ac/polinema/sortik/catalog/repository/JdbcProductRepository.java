package id.ac.polinema.sortik.catalog.repository;

import id.ac.polinema.sortik.catalog.entity.Product;
import id.ac.polinema.sortik.catalog.photo.PhotoSource;
import id.ac.polinema.sortik.core.AppException;
import id.ac.polinema.sortik.core.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcProductRepository implements ProductRepository {
    private static final String PRODUCT_COLUMNS =
            "p.id, p.nama, p.kategori_id, p.harga, p.diskon, p.stok, p.rak_kode, p.deskripsi, "
            + "f.berkas AS foto, COALESCE((SELECT SUM(i.jumlah) FROM pesanan_item i "
            + "JOIN pesanan o ON o.id = i.pesanan_id WHERE i.produk_id = p.id "
            + "AND o.status <> 'Dibatalkan'), 0)::int AS terjual";

    @Override
    public List<Product> findAll() {
        String sql = "SELECT " + PRODUCT_COLUMNS + " FROM produk p " + PHOTO_JOIN + " ORDER BY p.id";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            List<Product> products = new ArrayList<>();
            while (rows.next()) {
                products.add(Product.fromRow(rows));
            }
            return products;
        } catch (SQLException e) {
            throw databaseError(e);
        }
    }

    @Override
    public Optional<Product> findById(long id) {
        String sql = "SELECT " + PRODUCT_COLUMNS + " FROM produk p " + PHOTO_JOIN + " WHERE p.id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(Product.fromRow(rows)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw databaseError(e);
        }
    }

    @Override
    public Product create(Product product) {
        String sql = "INSERT INTO produk (nama, kategori_id, harga, diskon, stok, deskripsi) "
                + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                long id;
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, product.getNama());
                    statement.setString(2, product.getKategoriId());
                    statement.setInt(3, product.getHarga());
                    statement.setInt(4, product.getDiskon());
                    statement.setInt(5, product.getStok());
                    statement.setString(6, product.getDeskripsi());
                    try (ResultSet row = statement.executeQuery()) {
                        if (!row.next()) {
                            throw new SQLException("Produk baru tidak menghasilkan id.");
                        }
                        id = row.getLong("id");
                    }
                }
                writePhoto(connection, id, product.getFoto());
                Product created = findById(connection, id)
                        .orElseThrow(() -> new AppException("Barang tidak ditemukan."));
                connection.commit();
                return created;
            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                throw new AppException("Pilih kategori yang valid.", e);
            }
            throw databaseError(e);
        }
    }

    @Override
    public Product update(Product product, Integer stokSaatFormDibuka) {
        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int stokSekarang;
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT stok FROM produk WHERE id = ? FOR UPDATE")) {
                    statement.setLong(1, product.getId());
                    try (ResultSet row = statement.executeQuery()) {
                        if (!row.next()) {
                            throw new AppException("Barang tidak ditemukan.");
                        }
                        stokSekarang = row.getInt("stok");
                    }
                }
                int stokBaru = stokSaatFormDibuka == null
                        ? product.getStok()
                        : stokSekarang + (product.getStok() - stokSaatFormDibuka);
                if (stokBaru < 0) {
                    throw new AppException("Stok sudah berubah sejak form dibuka (sekarang "
                            + stokSekarang + "). Muat ulang lalu coba lagi.");
                }
                if (stokBaru > 1_000_000) {
                    throw new AppException("Stok harus bilangan bulat 0–1000000.");
                }
                String sql = "UPDATE produk SET nama = ?, kategori_id = ?, harga = ?, diskon = ?, "
                        + "stok = ?, deskripsi = ? WHERE id = ?";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, product.getNama());
                    statement.setString(2, product.getKategoriId());
                    statement.setInt(3, product.getHarga());
                    statement.setInt(4, product.getDiskon());
                    statement.setInt(5, stokBaru);
                    statement.setString(6, product.getDeskripsi());
                    statement.setLong(7, product.getId());
                    statement.executeUpdate();
                }
                writePhoto(connection, product.getId(), product.getFoto());
                Product saved = findById(connection, product.getId())
                        .orElseThrow(() -> new AppException("Barang tidak ditemukan."));
                connection.commit();
                return saved;
            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                throw new AppException("Pilih kategori yang valid.", e);
            }
            throw databaseError(e);
        }
    }

    @Override
    public void delete(long id) {
        String sql = "DELETE FROM produk WHERE id = ? AND NOT EXISTS "
                + "(SELECT 1 FROM pesanan_item WHERE produk_id = ?) RETURNING id";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.setLong(2, id);
            try (ResultSet row = statement.executeQuery()) {
                if (row.next()) {
                    return;
                }
            }
            if (findById(id).isEmpty()) {
                throw new AppException("Barang tidak ditemukan.");
            }
            throw new AppException("Barang ini sudah ada di riwayat pesanan. Kosongkan stoknya saja bila tidak dijual lagi.");
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                throw new AppException("Barang ini sudah ada di riwayat pesanan. Kosongkan stoknya saja bila tidak dijual lagi.", e);
            }
            throw databaseError(e);
        }
    }

    private static final String PHOTO_JOIN =
            "LEFT JOIN LATERAL (SELECT berkas FROM produk_foto WHERE produk_id = p.id "
            + "ORDER BY utama DESC, urutan, id LIMIT 1) f ON true";

    private void writePhoto(Connection connection, long productId, PhotoSource photo) throws SQLException {
        try (PreparedStatement delete = connection.prepareStatement(
                "DELETE FROM produk_foto WHERE produk_id = ?")) {
            delete.setLong(1, productId);
            delete.executeUpdate();
        }
        if (photo == null) {
            return;
        }
        String sql = "INSERT INTO produk_foto (produk_id, berkas, utama, urutan) VALUES (?, ?, true, 0)";
        try (PreparedStatement insert = connection.prepareStatement(sql)) {
            insert.setLong(1, productId);
            insert.setString(2, photo.nilaiSimpanan());
            insert.executeUpdate();
        }
    }

    private Optional<Product> findById(Connection connection, long id) throws SQLException {
        String sql = "SELECT " + PRODUCT_COLUMNS + " FROM produk p " + PHOTO_JOIN + " WHERE p.id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet row = statement.executeQuery()) {
                return row.next() ? Optional.of(Product.fromRow(row)) : Optional.empty();
            }
        }
    }

    private void rollback(Connection connection, Exception cause) {
        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            cause.addSuppressed(rollbackError);
        }
    }

    private AppException databaseError(SQLException e) {
        return new AppException("Kesalahan database pada data produk.", e);
    }
}
