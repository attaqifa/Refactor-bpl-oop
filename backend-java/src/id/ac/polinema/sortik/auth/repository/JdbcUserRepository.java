package id.ac.polinema.sortik.auth.repository;

import id.ac.polinema.sortik.auth.entity.User;
import id.ac.polinema.sortik.auth.entity.UserFactory;
import id.ac.polinema.sortik.core.Database;
import java.sql.*;
import java.time.Instant;
import java.util.Optional;

// class ini menjalankan query database untuk kebutuhan auth
public class JdbcUserRepository implements UserRepository {
    @Override
    // mengambil data akun dari database berdasarkan email
    public Optional<User> findByEmail(String email){
        String sql = "SELECT id, nama, email, role FROM pengguna WHERE lower(email) = lower(?)";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(UserFactory.fromRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) { throw databaseError(e); }
    }

    @Override
    // mengambil hash kata sandi yang tersimpan
    public Optional<String> findPasswordHash(String email){
        return findString("SELECT sandi_hash FROM pengguna WHERE lower(email)=lower(?)", email, "sandi_hash");
    }

    @Override
    // mengambil status akun, misalnya aktif atau nonaktif
    public Optional<String> findStatus(String email){
        return findString("SELECT status FROM pengguna WHERE lower(email)=lower(?)", email, "status");
    }

    // helper untuk mengambil satu kolom data berbentuk teks
    private Optional<String> findString(String sql, String value, String column){
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.ofNullable(rs.getString(column)) : Optional.empty();
            }
        } catch (SQLException e) { throw databaseError(e); }
    }

    @Override
    // menyimpan akun baru dan role-nya selalu pembeli
    public User registerPembeli(String nama, String email, String passwordHash){
        String sql = "INSERT INTO pengguna(nama,email,sandi_hash,role) VALUES(?,?,?,'pembeli') RETURNING id,nama,email,role";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, email);
            ps.setString(3, passwordHash);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Data pengguna tidak berhasil dibuat.");
                return UserFactory.fromRow(rs);
            }
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) throw new IllegalArgumentException("Email sudah terdaftar.");
            throw databaseError(e);
        }
    }

    @Override
    // mengecek apakah waktu kunci login masih berlaku
    public boolean isLocked(String key){
        String sql = "SELECT sampai FROM login_gagal WHERE kunci=? AND sampai > now()";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, key);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) { throw databaseError(e); }
    }

    @Override
    // menambah jumlah login gagal dan mengunci setelah lima kali
    public int recordFailedLogin(String key){
        String sql = "INSERT INTO login_gagal(kunci,jumlah,sampai) VALUES(?,1,NULL) "
                + "ON CONFLICT(kunci) DO UPDATE SET jumlah=CASE WHEN login_gagal.sampai IS NOT NULL "
                + "AND login_gagal.sampai <= now() THEN 1 ELSE login_gagal.jumlah+1 END, "
                + "sampai=CASE WHEN (CASE WHEN login_gagal.sampai IS NOT NULL AND login_gagal.sampai <= now() "
                + "THEN 1 ELSE login_gagal.jumlah+1 END) >= 5 THEN now()+interval '60 seconds' ELSE NULL END "
                + "RETURNING jumlah";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, key);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        } catch (SQLException e) { throw databaseError(e); }
    }

    @Override
    // menghapus catatan gagal setelah login berhasil
    public void clearFailedLogin(String key){
        execute("DELETE FROM login_gagal WHERE kunci=?", ps -> ps.setString(1, key));
    }

    @Override
    // menyimpan hash token reset dan batas waktunya
    public void saveResetToken(String email, String tokenHash, Instant expiresAt){
        String sql = "UPDATE pengguna SET reset_token_hash=?, reset_expires_at=? WHERE lower(email)=lower(?)";
        execute(sql, ps -> { ps.setString(1, tokenHash); ps.setTimestamp(2, Timestamp.from(expiresAt)); ps.setString(3, email); });
    }

    @Override
    // mencari akun dengan token reset yang masih berlaku
    public Optional<Long> findIdByValidResetToken(String tokenHash){
        String sql = "SELECT id FROM pengguna WHERE reset_token_hash=? AND reset_expires_at > now()";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tokenHash);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(rs.getLong(1)) : Optional.empty(); }
        } catch (SQLException e) { throw databaseError(e); }
    }

    @Override
    // mengganti kata sandi dan menghapus token reset lama
    public void updatePassword(long userId, String passwordHash){
        String sql = "UPDATE pengguna SET sandi_hash=?, reset_token_hash=NULL, reset_expires_at=NULL, password_version=password_version+1 WHERE id=?";
        execute(sql, ps -> { ps.setString(1, passwordHash); ps.setLong(2, userId); });
    }

    // helper untuk menjalankan query yang mengubah data
    private void execute(String sql, SqlBinder binder){
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            binder.bind(ps);
            ps.executeUpdate();
        } catch (SQLException e) { throw databaseError(e); }
    }

    // mengubah error sql jadi pesan error aplikasi
    private RuntimeException databaseError(SQLException e){
        return new IllegalStateException("Kesalahan database: " + e.getMessage(), e);
    }

    private interface SqlBinder{
        void bind(PreparedStatement statement) throws SQLException;
    }
}
