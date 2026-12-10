package id.ac.polinema.sortik.catalog.entity;

import id.ac.polinema.sortik.catalog.photo.PhotoSource;
import id.ac.polinema.sortik.catalog.photo.PhotoSourceFactory;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Store {
    private final int id;
    private final String nama;
    private final String alamat;
    private final String jam;
    private final String wa;
    private final int ongkir;
    private final PhotoSource logo;
    private final PhotoSource qris;
    private final List<BankAccount> rekening;

    public Store(int id, String nama, String alamat, String jam, String wa, int ongkir,
                 PhotoSource logo, PhotoSource qris, List<BankAccount> rekening) {
        this.id = id;
        this.nama = nama;
        this.alamat = alamat;
        this.jam = jam;
        this.wa = wa;
        this.ongkir = ongkir;
        this.logo = logo;
        this.qris = qris;
        this.rekening = Collections.unmodifiableList(new ArrayList<>(rekening));
    }

    public static Store fromRow(ResultSet row, List<BankAccount> rekening) throws SQLException {
        return new Store(row.getInt("id"), row.getString("nama"), row.getString("alamat"),
                row.getString("jam"), row.getString("wa"), row.getInt("ongkir"),
                PhotoSourceFactory.fromStoredValue(row.getString("logo")),
                PhotoSourceFactory.fromStoredValue(row.getString("qris")), rekening);
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public String getAlamat() { return alamat; }
    public String getJam() { return jam; }
    public String getWa() { return wa; }
    public int getOngkir() { return ongkir; }
    public PhotoSource getLogo() { return logo; }
    public PhotoSource getQris() { return qris; }
    public List<BankAccount> getRekening() { return rekening; }
}
