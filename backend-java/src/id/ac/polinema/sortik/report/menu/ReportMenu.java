package id.ac.polinema.sortik.report.menu;

import id.ac.polinema.sortik.auth.entity.Session;
import id.ac.polinema.sortik.core.Menu;
import id.ac.polinema.sortik.report.entity.FinanceReport;
import id.ac.polinema.sortik.report.export.ReportExporter;
import id.ac.polinema.sortik.report.service.FinanceReportService;

public class ReportMenu implements Menu {
    private final FinanceReportService service;
    private final ReportExporter exporter;
    private final Session session;

    public ReportMenu(FinanceReportService service, ReportExporter exporter, Session session) {
        this.service = service;
        this.exporter = exporter;
        this.session = session;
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
