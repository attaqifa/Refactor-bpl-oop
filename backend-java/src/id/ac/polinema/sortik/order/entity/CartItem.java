package id.ac.polinema.sortik.order.entity;

import java.sql.ResultSet;
import java.sql.SQLException;

public class CartItem {
    private final long produkId;
    private final int jumlah;

    public CartItem(long produkId, int jumlah) {
        this.produkId = produkId;
        this.jumlah = jumlah;
    }

    public static CartItem fromRow(ResultSet row) throws SQLException {
        return new CartItem(row.getLong("produk_id"), row.getInt("jumlah"));
    }

    public long getProdukId() {
        return produkId;
    }

    public int getJumlah() {
        return jumlah;
    }
}
