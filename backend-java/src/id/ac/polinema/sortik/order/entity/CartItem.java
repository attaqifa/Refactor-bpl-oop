package id.ac.polinema.sortik.order.entity;

import java.sql.ResultSet;
import java.sql.SQLException;

// Menyimpan data satu barang di keranjang
public class CartItem {
    // Data dibuat private supaya tidak bisa diubah dari class lain
    private final long produkId;
    private final int jumlah;

    // Constructor, mengisi data saat objek dibuat
    public CartItem(long produkId, int jumlah) {
        this.produkId = produkId;
        this.jumlah = jumlah;
    }

    // Mengambil satu baris dari database, lalu dijadikan objek CartItem
    public static CartItem fromRow(ResultSet row) throws SQLException {
        return new CartItem(row.getLong("produk_id"), row.getInt("jumlah"));
    }

    // Getter, dipakai class lain untuk membaca data
    public long getProdukId() {
        return produkId;
    }

    public int getJumlah() {
        return jumlah;
    }
}
