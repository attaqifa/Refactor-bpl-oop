package id.ac.polinema.sortik.catalog.repository;

import id.ac.polinema.sortik.catalog.file.BuktiTransfer;
import id.ac.polinema.sortik.catalog.file.FotoProduk;
import id.ac.polinema.sortik.catalog.file.StoredFile;
import id.ac.polinema.sortik.core.AppException;
import id.ac.polinema.sortik.core.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class JdbcFileStorage implements FileStorage {
    @Override
    public void save(StoredFile file) {
        String sql = "INSERT INTO berkas (jenis, nama, mime, isi) VALUES (?, ?, ?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, file.getJenis());
            statement.setString(2, file.getNama());
            statement.setString(3, file.getMime());
            statement.setBytes(4, file.getIsi());
            statement.executeUpdate();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new AppException("Nama berkas sudah digunakan.", e);
            }
            throw databaseError(e);
        }
    }

    @Override
    public Optional<FotoProduk> findFoto(String nama) {
        String sql = "SELECT mime, isi FROM berkas WHERE jenis = 'foto' AND nama = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, nama);
            try (ResultSet row = statement.executeQuery()) {
                return row.next() ? Optional.of(new FotoProduk(nama, row.getString("mime"), row.getBytes("isi")))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw databaseError(e);
        }
    }

    @Override
    public Optional<BuktiTransfer> findBukti(String nama) {
        String sql = "SELECT b.mime, b.isi, COALESCE((SELECT p.pembeli_id FROM pesanan p "
                + "WHERE p.bukti = b.nama ORDER BY p.id LIMIT 1), -1) AS pemilik_id "
                + "FROM berkas b WHERE b.jenis = 'bukti' AND b.nama = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, nama);
            try (ResultSet row = statement.executeQuery()) {
                return row.next() ? Optional.of(new BuktiTransfer(nama, row.getString("mime"),
                        row.getBytes("isi"), row.getLong("pemilik_id"))) : Optional.empty();
            }
        } catch (SQLException e) {
            throw databaseError(e);
        }
    }

    @Override
    public boolean existsFoto(String nama) {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT 1 FROM berkas WHERE jenis = 'foto' AND nama = ?")) {
            statement.setString(1, nama);
            try (ResultSet row = statement.executeQuery()) {
                return row.next();
            }
        } catch (SQLException e) {
            throw databaseError(e);
        }
    }

    @Override
    public void deleteIfUnreferenced(String nama) {
        String sql = "DELETE FROM berkas b WHERE b.jenis = 'foto' AND b.nama = ? "
                + "AND NOT EXISTS (SELECT 1 FROM produk_foto WHERE berkas = ?) "
                + "AND NOT EXISTS (SELECT 1 FROM toko WHERE logo = ? OR qris = ?) "
                + "AND NOT EXISTS (SELECT 1 FROM pengguna WHERE avatar = ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 1; i <= 5; i++) {
                statement.setString(i, nama);
            }
            statement.executeUpdate();
        } catch (SQLException e) {
            throw databaseError(e);
        }
    }

    private AppException databaseError(SQLException e) {
        return new AppException("Kesalahan database pada berkas.", e);
    }
}
