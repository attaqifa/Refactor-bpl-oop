package id.ac.polinema.sortik.order.payment;

public class KasirPayment implements PaymentMethod {
    @Override
    public String label() {
        return "Bayar di kasir";
    }

    @Override
    public boolean butuhBuktiTransfer() {
        return false;
    }
    
}
