package id.ac.polinema.sortik.report.service;

import id.ac.polinema.sortik.report.entity.FinanceReport;
import id.ac.polinema.sortik.report.repository.FinanceRepository;

public class FinanceReportService {
    private final FinanceRepository repository;

    public FinanceReportService(FinanceRepository repository) {
        this.repository = repository;
    }

    public FinanceReport buatLaporan() {
        long pendapatan = repository.totalPendapatan();
        long pengeluaran = repository.totalPengeluaran();
        return new FinanceReport(pendapatan, pengeluaran);
    }
}
