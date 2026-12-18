package id.ac.polinema.sortik.order.payment;

// Cara bayar dengan transfer ke admin
public class TransferPayment implements PaymentMethod {
    @Override
    public String label() {
        return "Transfer ke admin";
    }
}
