package id.ac.polinema.sortik.catalog.repository;

import id.ac.polinema.sortik.catalog.entity.Category;
import id.ac.polinema.sortik.core.AppException;
import id.ac.polinema.sortik.core.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcCategoryRepository implements CategoryRepository {
    @Override
    public List<Category> findAll() {
        String sql = "SELECT id, nama, COALESCE(lucide, '') AS lucide, urutan "
                + "FROM kategori ORDER BY urutan, nama";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            List<Category> categories = new ArrayList<>();
            while (rows.next()) {
                categories.add(Category.fromRow(rows));
            }
            return categories;
        } catch (SQLException e) {
            throw databaseError(e);
        }
    }

    @Override
    public Optional<Category> findById(String id) {
        String sql = "SELECT id, nama, COALESCE(lucide, '') AS lucide, urutan FROM kategori WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            try (ResultSet row = statement.executeQuery()) {
                return row.next() ? Optional.of(Category.fromRow(row)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw databaseError(e);
        }
    }

    @Override
    public boolean isUsedByProducts(String id) {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT 1 FROM produk WHERE kategori_id = ? LIMIT 1")) {
            statement.setString(1, id);
            try (ResultSet row = statement.executeQuery()) {
                return row.next();
            }
        } catch (SQLException e) {
            throw databaseError(e);
        }
    }

    @Override
    public void create(Category category) {
        String sql = "INSERT INTO kategori (id, nama, lucide, urutan) "
                + "VALUES (?, ?, ?, (SELECT COALESCE(MAX(urutan), 0) + 1 FROM kategori))";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, category.getId());
            statement.setString(2, category.getNama());
            statement.setString(3, category.getLucide());
            statement.executeUpdate();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new AppException("Kategori \"" + category.getNama() + "\" sudah ada.", e);
            }
            throw databaseError(e);
        }
    }

    @Override
    public void update(Category category) {
        String sql = "UPDATE kategori SET nama = ?, lucide = ? WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, category.getNama());
            statement.setString(2, category.getLucide());
            statement.setString(3, category.getId());
            if (statement.executeUpdate() == 0) {
                throw new AppException("Kategori tidak ditemukan.");
            }
        } catch (SQLException e) {
            throw databaseError(e);
        }
    }

    @Override
    public void delete(String id) {
        String sql = "DELETE FROM kategori WHERE id = ? AND NOT EXISTS "
                + "(SELECT 1 FROM produk WHERE kategori_id = ?) RETURNING id";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            statement.setString(2, id);
            try (ResultSet row = statement.executeQuery()) {
                if (row.next()) {
                    return;
                }
            }
            if (findById(id).isEmpty()) {
                throw new AppException("Kategori tidak ditemukan.");
            }
            throw new AppException("Kategori masih dipakai barang — pindahkan dulu barangnya ke kategori lain.");
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                throw new AppException("Kategori masih dipakai barang — pindahkan dulu barangnya ke kategori lain.", e);
            }
            throw databaseError(e);
        }
    }

    private AppException databaseError(SQLException e) {
        return new AppException("Kesalahan database pada kategori.", e);
    }
}
