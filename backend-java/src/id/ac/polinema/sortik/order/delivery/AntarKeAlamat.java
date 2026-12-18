package id.ac.polinema.sortik.order.delivery;

// Turunan DeliveryMethod, barang dikirim ke alamat pembeli
public class AntarKeAlamat extends DeliveryMethod {
    @Override
    public int hitungOngkir(int ongkirToko) {
        return ongkirToko;
    }
    @Override
    public void validasiAlamat(String alamat) {
        // Alamat wajib diisi karena barang akan dikirim
        if (alamat == null || alamat.isBlank()) {
            throw new IllegalArgumentException("Alamat tidak boleh kosong.");
        }
    }
    @Override 
    public String kode() {
        return "antar";
    }
    @Override
    public String label() {
        return "Antar ke alamat";
    }
}
