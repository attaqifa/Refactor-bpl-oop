package id.ac.polinema.sortik.catalog.entity;

import java.sql.ResultSet;
import java.sql.SQLException;

public class Category {
    private final String id;
    private final String nama;
    private final String lucide;
    private final int urutan;

    public Category(String id, String nama, String lucide, int urutan) {
        this.id = id;
        this.nama = nama;
        this.lucide = lucide;
        this.urutan = urutan;
    }

    public static Category fromRow(ResultSet row) throws SQLException {
        return new Category(row.getString("id"), row.getString("nama"),
                row.getString("lucide"), row.getInt("urutan"));
    }

    public String getId() { return id; }
    public String getNama() { return nama; }
    public String getLucide() { return lucide; }
    public int getUrutan() { return urutan; }
}
