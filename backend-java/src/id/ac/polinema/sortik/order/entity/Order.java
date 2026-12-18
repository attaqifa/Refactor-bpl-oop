package id.ac.polinema.sortik.order.entity;

import java.sql.ResultSet;
import java.sql.SQLException;

// Menyimpan data satu pesanan
public class Order {
    // Data dibuat private supaya tidak bisa diubah dari class lain
    private final long id;
    private final long pembeliId;
    private final String cara;
    private final String bayar;
    private final String alamat;
    private final int ongkir;
    private final String status;
    private final boolean lunas;

    // Constructor, mengisi data saat objek dibuat
    public Order(long id, long pembeliId, String cara, String bayar, String alamat, int ongkir, String status, boolean lunas) {
        this.id = id;
        this.pembeliId = pembeliId;
        this.cara = cara;
        this.bayar = bayar;
        this.alamat = alamat;
        this.ongkir = ongkir;
        this.status = status;
        this.lunas = lunas;
    }

    // Getter, dipakai class lain untuk membaca data
    public long getId() {
        return id;
    }

    public long getPembeliId() {
        return pembeliId;
    }

    public String getCara() {
        return cara;
    }

    public String getBayar() {
        return bayar;
    }

    public String getAlamat() {
        return alamat;
    }

    public int getOngkir() {
        return ongkir;
    }

    public String getStatus() {
        return status;
    }

    public boolean isLunas() {
        return lunas;
    }
    // Mengambil satu baris dari database, lalu dijadikan objek Order
    public static Order fromRow(ResultSet row) throws SQLException {
        return new Order(row.getLong("id"), row.getLong("pembeli_id"), row.getString("cara"), row.getString("bayar"), row.getString("alamat"), row.getInt("ongkir"), row.getString("status"), row.getBoolean("lunas"));
    }
}
