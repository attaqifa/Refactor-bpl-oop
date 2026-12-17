package id.ac.polinema.sortik.report.menu;

import id.ac.polinema.sortik.core.Menu;
import id.ac.polinema.sortik.report.entity.FinanceReport;
import id.ac.polinema.sortik.report.export.ReportExporter;
import id.ac.polinema.sortik.report.service.FinanceReportService;

public class ReportMenu implements Menu {
    private final FinanceReportService service;
    private final ReportExporter exporter;

    public ReportMenu(FinanceReportService service, ReportExporter exporter) {
        this.service = service;
        this.exporter = exporter;
    }

    @Override
    public String title() {
        return "Laporan keuangan";
    }

    @Override
    public void run() {
        FinanceReport report = service.buatLaporan();
        exporter.export(report);
    }
}
