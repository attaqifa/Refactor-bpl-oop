package id.ac.polinema.sortik.order.entity;
import java.sql.ResultSet;
import java.sql.SQLException;

public class OrderItem {
    private final long produkId;
    private final int jumlah;
    private final int hargaSatuan;

    public OrderItem(long produkId, int jumlah, int hargaSatuan) {
        this.produkId = produkId;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
    }
    public static OrderItem fromRow(ResultSet row) throws SQLException {
        return new OrderItem(row.getLong("produk_id") , row.getInt("jumlah"), row.getInt("harga_satuan"));
    }
    public long getProdukId() {
        return produkId;
    }
    public int getJumlah() {
        return jumlah;
    }
    public int getHargaSatuan() {
        return hargaSatuan;
    }
}
