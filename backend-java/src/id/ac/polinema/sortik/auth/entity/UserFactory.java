package id.ac.polinema.sortik.auth.entity;

import java.sql.ResultSet;
import java.sql.SQLException;

public final class UserFactory {
    private UserFactory() { }

    public static User fromRow(ResultSet barisData) throws SQLException {
        long id = barisData.getLong("id");
        String nama = barisData.getString("nama");
        String email = barisData.getString("email");
        String peran = barisData.getString("role");

        switch (peran) {
            case "pembeli": return new Pembeli(id, nama, email);
            case "staff": return new Staff(id, nama, email);
            case "admin": return new Admin(id, nama, email);
            default: throw new SQLException("Role pengguna tidak dikenal: " + peran);
        }
    }
}
