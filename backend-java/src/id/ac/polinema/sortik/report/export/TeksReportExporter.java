package id.ac.polinema.sortik.report.export;

import id.ac.polinema.sortik.report.entity.FinanceReport;

import java.text.NumberFormat;
import java.util.Locale;

public class TeksReportExporter implements ReportExporter {

    @Override
    public void export(FinanceReport report) {
        System.out.println("=== LAPORAN KEUANGAN ===");
        System.out.println("Pendapatan  : " + rupiah(report.getPendapatan()));
        System.out.println("Pengeluaran : " + rupiah(report.getPengeluaran()));
        System.out.println("Laba        : " + rupiah(report.getLaba()));
    }

    private String rupiah(long nilai) {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"));
        return "Rp " + format.format(nilai);
    }
}
