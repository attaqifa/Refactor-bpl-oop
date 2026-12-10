package id.ac.polinema.sortik.catalog.entity;

import id.ac.polinema.sortik.catalog.photo.PhotoSource;
import id.ac.polinema.sortik.catalog.photo.PhotoSourceFactory;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Product {
    private final long id;
    private final String nama;
    private final String kategoriId;
    private final int harga;
    private final int diskon;
    private final int stok;
    private final String rakKode;
    private final String deskripsi;
    private final PhotoSource foto;
    private final int terjual;

    public Product(long id, String nama, String kategoriId, int harga, int diskon, int stok,
                   String rakKode, String deskripsi, PhotoSource foto, int terjual) {
        this.id = id;
        this.nama = nama;
        this.kategoriId = kategoriId;
        this.harga = harga;
        this.diskon = diskon;
        this.stok = stok;
        this.rakKode = rakKode;
        this.deskripsi = deskripsi;
        this.foto = foto;
        this.terjual = terjual;
    }

    public static Product fromRow(ResultSet row) throws SQLException {
        return new Product(
                row.getLong("id"),
                row.getString("nama"),
                row.getString("kategori_id"),
                row.getInt("harga"),
                row.getInt("diskon"),
                row.getInt("stok"),
                row.getString("rak_kode"),
                row.getString("deskripsi"),
                PhotoSourceFactory.fromStoredValue(row.getString("foto")),
                row.getInt("terjual"));
    }

    public long getId() { return id; }
    public String getNama() { return nama; }
    public String getKategoriId() { return kategoriId; }
    public int getHarga() { return harga; }
    public int getDiskon() { return diskon; }
    public int getStok() { return stok; }
    public String getRakKode() { return rakKode; }
    public String getDeskripsi() { return deskripsi; }
    public PhotoSource getFoto() { return foto; }
    public int getTerjual() { return terjual; }

    public int hargaJual() {
        return (int) Math.round((double) harga * (100 - diskon) / 10_000) * 100;
    }
}
