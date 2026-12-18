package id.ac.polinema.sortik.order.payment;

// Interface untuk semua cara bayar
public interface PaymentMethod {
    // Nama cara bayar, ditampilkan di menu dan disimpan ke database
    String label();
}
