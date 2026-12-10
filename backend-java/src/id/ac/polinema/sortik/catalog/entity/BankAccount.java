package id.ac.polinema.sortik.catalog.entity;

public class BankAccount {
    private final String bank;
    private final String nomor;
    private final String atasNama;

    public BankAccount(String bank, String nomor, String atasNama) {
        this.bank = bank;
        this.nomor = nomor;
        this.atasNama = atasNama;
    }

    public String getBank() { return bank; }
    public String getNomor() { return nomor; }
    public String getAtasNama() { return atasNama; }
}
