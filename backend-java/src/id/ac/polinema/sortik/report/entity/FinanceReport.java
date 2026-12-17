package id.ac.polinema.sortik.report.entity;

public class FinanceReport {
    private final long pendapatan;
    private final long pengeluaran;

    public FinanceReport(long pendapatan, long pengeluaran) {
        this.pendapatan = pendapatan;
        this.pengeluaran = pengeluaran;
    }

    public long getPendapatan() {
        return pendapatan;
    }

    public long getPengeluaran() {
        return pengeluaran;
    }

    public long getLaba() {
        return pendapatan - pengeluaran;
    }
}
