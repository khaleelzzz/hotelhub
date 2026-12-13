package edu.najah.hotelhub.report;

import java.nio.file.Path;

public interface ReportExporter {
    Path export(MonthlyReport report, String formattedText);
}
