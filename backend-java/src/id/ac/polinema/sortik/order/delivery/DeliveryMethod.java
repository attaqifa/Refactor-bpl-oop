package id.ac.polinema.sortik.order.delivery;

// Class induk untuk semua cara pengiriman
public abstract class DeliveryMethod {
    // Method abstract tidak punya isi, jadi wajib diisi oleh class turunan
    public abstract int hitungOngkir(int ongkirToko);

    public abstract void validasiAlamat(String alamat);

    // Kode disimpan ke database
    public abstract String kode();

    // Label ditampilkan di menu
    public abstract String label();
}

