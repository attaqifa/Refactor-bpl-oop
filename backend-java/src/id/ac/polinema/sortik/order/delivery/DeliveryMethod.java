package id.ac.polinema.sortik.order.delivery;

public abstract class DeliveryMethod {
    public abstract int hitungOngkir(int ongkirToko);

    public abstract void validasiAlamat(String alamat);

    public abstract String kode();

    public abstract String label();
}

