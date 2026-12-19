package id.ac.polinema.sortik.order.payment;

// Demo OCP: jenis pembayaran baru, ditambah tanpa mengubah OrderService dan OrderMenu
public class QrisPayment implements PaymentMethod {
    @Override
    public String label() {
        return "QRIS";
    }
}
