package id.ac.polinema.sortik.auth.entity;

import java.sql.ResultSet;
import java.sql.SQLException;

// class ini memilih objek pembeli, staff, atau admin dari data database
public final class UserFactory {
    // constructor dibuat private karena class ini cukup dipakai lewat method static
    private UserFactory() { }

    // mengubah data dari database menjadi objek sesuai role pengguna
    public static User fromRow(ResultSet row) throws SQLException {
        long id = row.getLong("id");
        String nama = row.getString("nama");
        String email = row.getString("email");
        String role = row.getString("role");

        switch (role) {
            case "pembeli": return new Pembeli(id, nama, email);
            case "staff": return new Staff(id, nama, email);
            case "admin": return new Admin(id, nama, email);
            default: throw new SQLException("Role pengguna tidak dikenal: " + role);
        }
    }
}
