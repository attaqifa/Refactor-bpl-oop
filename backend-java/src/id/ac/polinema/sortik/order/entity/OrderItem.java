package id.ac.polinema.sortik.order.entity;

// Menyimpan data satu barang di dalam pesanan
public class OrderItem {
    private final long produkId;
    private final int jumlah;
    // Harga ikut disimpan supaya pesanan lama tidak berubah saat harga produk naik
    private final int hargaSatuan;

    // Constructor, mengisi data saat objek dibuat
    public OrderItem(long produkId, int jumlah, int hargaSatuan) {
        this.produkId = produkId;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
    }
    // Getter, dipakai class lain untuk membaca data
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
