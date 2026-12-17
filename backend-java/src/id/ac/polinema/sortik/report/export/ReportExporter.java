package id.ac.polinema.sortik.report.export;

import id.ac.polinema.sortik.report.entity.FinanceReport;

public interface ReportExporter {
    void export(FinanceReport report);
}
