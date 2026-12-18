package id.ac.polinema.sortik.order.payment;

// Cara bayar langsung di kasir toko
public class KasirPayment implements PaymentMethod {
    @Override
    public String label() {
        return "Bayar di kasir";
    }
    
}
