package id.ac.polinema.sortik.order.payment;

public class TransferPayment implements PaymentMethod {
    @Override
    public String label() {
        return "Transfer ke admin";
    }
}
