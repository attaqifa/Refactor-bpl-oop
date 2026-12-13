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
    public Optional<User> cariEmail(String email){
        String perintahSql = "SELECT id, nama, email, role FROM pengguna WHERE lower(email) = lower(?)";
        try (Connection koneksi = Database.getConnection(); PreparedStatement pernyataan = koneksi.prepareStatement(perintahSql)) {
            pernyataan.setString(1, email);
            try (ResultSet hasilQuery = pernyataan.executeQuery()) {
                return hasilQuery.next() ? Optional.of(UserFactory.fromRow(hasilQuery)) : Optional.empty();
            }
        } catch (SQLException kesalahanSql) { throw pesanDatabase(kesalahanSql); }
    }

    @Override
    // mengambil hash kata sandi yang tersimpan
    public Optional<String> ambilHash(String email){
        return ambilTeks("SELECT sandi_hash FROM pengguna WHERE lower(email)=lower(?)", email, "sandi_hash");
    }

    @Override
    // mengambil status akun, misalnya aktif atau nonaktif
    public Optional<String> ambilStatus(String email){
        return ambilTeks("SELECT status FROM pengguna WHERE lower(email)=lower(?)", email, "status");
    }

    // helper untuk mengambil satu kolom data berbentuk teks
    private Optional<String> ambilTeks(String perintahSql, String nilai, String namaKolom){
        try (Connection koneksi = Database.getConnection(); PreparedStatement pernyataan = koneksi.prepareStatement(perintahSql)) {
            pernyataan.setString(1, nilai);
            try (ResultSet hasilQuery = pernyataan.executeQuery()) {
                return hasilQuery.next() ? Optional.ofNullable(hasilQuery.getString(namaKolom)) : Optional.empty();
            }
        } catch (SQLException kesalahanSql) { throw pesanDatabase(kesalahanSql); }
    }

    @Override
    // menyimpan akun baru dan role-nya selalu pembeli
    public User simpanPembeli(String nama, String email, String hashKataSandi){
        String perintahSql = "INSERT INTO pengguna(nama,email,sandi_hash,role) VALUES(?,?,?,'pembeli') RETURNING id,nama,email,role";
        try (Connection koneksi = Database.getConnection(); PreparedStatement pernyataan = koneksi.prepareStatement(perintahSql)) {
            pernyataan.setString(1, nama);
            pernyataan.setString(2, email);
            pernyataan.setString(3, hashKataSandi);
            try (ResultSet hasilQuery = pernyataan.executeQuery()) {
                if (!hasilQuery.next()) throw new SQLException("Data pengguna tidak berhasil dibuat.");
                return UserFactory.fromRow(hasilQuery);
            }
        } catch (SQLException kesalahanSql) {
            if ("23505".equals(kesalahanSql.getSQLState())) throw new IllegalArgumentException("Email sudah terdaftar.");
            throw pesanDatabase(kesalahanSql);
        }
    }

    @Override
    // mengecek apakah waktu kunci login masih berlaku
    public boolean terkunci(String kunciLogin){
        String perintahSql = "SELECT sampai FROM login_gagal WHERE kunci=? AND sampai > now()";
        try (Connection koneksi = Database.getConnection(); PreparedStatement pernyataan = koneksi.prepareStatement(perintahSql)) {
            pernyataan.setString(1, kunciLogin);
            try (ResultSet hasilQuery = pernyataan.executeQuery()) { return hasilQuery.next(); }
        } catch (SQLException kesalahanSql) { throw pesanDatabase(kesalahanSql); }
    }

    @Override
    // menambah jumlah login gagal dan mengunci setelah lima kali
    public int catatGagal(String kunciLogin){
        String perintahSql = "INSERT INTO login_gagal(kunci,jumlah,sampai) VALUES(?,1,NULL) "
                + "ON CONFLICT(kunci) DO UPDATE SET jumlah=CASE WHEN login_gagal.sampai IS NOT NULL "
                + "AND login_gagal.sampai <= now() THEN 1 ELSE login_gagal.jumlah+1 END, "
                + "sampai=CASE WHEN (CASE WHEN login_gagal.sampai IS NOT NULL AND login_gagal.sampai <= now() "
                + "THEN 1 ELSE login_gagal.jumlah+1 END) >= 5 THEN now()+interval '60 seconds' ELSE NULL END "
                + "RETURNING jumlah";
        try (Connection koneksi = Database.getConnection(); PreparedStatement pernyataan = koneksi.prepareStatement(perintahSql)) {
            pernyataan.setString(1, kunciLogin);
            try (ResultSet hasilQuery = pernyataan.executeQuery()) { hasilQuery.next(); return hasilQuery.getInt(1); }
        } catch (SQLException kesalahanSql) { throw pesanDatabase(kesalahanSql); }
    }

    @Override
    // menghapus catatan gagal setelah login berhasil
    public void hapusGagal(String kunciLogin){
        jalankan("DELETE FROM login_gagal WHERE kunci=?", pernyataan -> pernyataan.setString(1, kunciLogin));
    }

    @Override
    // menyimpan hash token reset dan batas waktunya
    public void simpanToken(String email, String hashToken, Instant waktuKedaluwarsa){
        String perintahSql = "UPDATE pengguna SET reset_token_hash=?, reset_expires_at=? WHERE lower(email)=lower(?)";
        jalankan(perintahSql, pernyataan -> { pernyataan.setString(1, hashToken); pernyataan.setTimestamp(2, Timestamp.from(waktuKedaluwarsa)); pernyataan.setString(3, email); });
    }

    @Override
    // mencari akun dengan token reset yang masih berlaku
    public Optional<Long> cariIdToken(String hashToken){
        String perintahSql = "SELECT id FROM pengguna WHERE reset_token_hash=? AND reset_expires_at > now()";
        try (Connection koneksi = Database.getConnection(); PreparedStatement pernyataan = koneksi.prepareStatement(perintahSql)) {
            pernyataan.setString(1, hashToken);
            try (ResultSet hasilQuery = pernyataan.executeQuery()) { return hasilQuery.next() ? Optional.of(hasilQuery.getLong(1)) : Optional.empty(); }
        } catch (SQLException kesalahanSql) { throw pesanDatabase(kesalahanSql); }
    }

    @Override
    // mengganti kata sandi dan menghapus token reset lama
    public void ubahSandi(long idPengguna, String hashKataSandi){
        String perintahSql = "UPDATE pengguna SET sandi_hash=?, reset_token_hash=NULL, reset_expires_at=NULL, password_version=password_version+1 WHERE id=?";
        jalankan(perintahSql, pernyataan -> { pernyataan.setString(1, hashKataSandi); pernyataan.setLong(2, idPengguna); });
    }

    // helper untuk menjalankan query yang mengubah data
    private void jalankan(String perintahSql, PengisiParameterSql pengisiParameter){
        try (Connection koneksi = Database.getConnection(); PreparedStatement pernyataan = koneksi.prepareStatement(perintahSql)) {
            pengisiParameter.isi(pernyataan);
            pernyataan.executeUpdate();
        } catch (SQLException kesalahanSql) { throw pesanDatabase(kesalahanSql); }
    }

    // mengubah error sql jadi pesan error aplikasi
    private RuntimeException pesanDatabase(SQLException kesalahanSql){
        return new IllegalStateException("Kesalahan database: " + kesalahanSql.getMessage(), kesalahanSql);
    }

    private interface PengisiParameterSql{
        void isi(PreparedStatement pernyataan) throws SQLException;
    }
}
