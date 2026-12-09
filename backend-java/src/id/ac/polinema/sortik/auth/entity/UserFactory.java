package id.ac.polinema.sortik.auth.entity;

import java.sql.ResultSet;
import java.sql.SQLException;

public final class UserFactory {
    private UserFactory() { }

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
