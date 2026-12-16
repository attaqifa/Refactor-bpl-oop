package id.ac.polinema.sortik.order.entity;

public class OrderItem {
    private final long produkId;
    private final int jumlah;
    private final int hargaSatuan;

    public OrderItem(long produkId, int jumlah, int hargaSatuan) {
        this.produkId = produkId;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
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
