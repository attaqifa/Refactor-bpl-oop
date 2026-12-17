package id.ac.polinema.sortik.order.delivery;

public class AmbilDiToko extends DeliveryMethod {
    @Override
    public int hitungOngkir(int ongkirToko) {
        return 0;
    }
    @Override
    public void validasiAlamat(String alamat) {
        // tidak perlu validasi alamat
    }
    @Override 
    public String kode() {
        return "ambil";
    }
    @Override
    public String label() {
        return "Ambil di toko";
    }
} 
    

