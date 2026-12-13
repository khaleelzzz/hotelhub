package edu.najah.hotelhub.report;

import edu.najah.hotelhub.exception.ReportExportException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class TextFileReportExporter implements ReportExporter {

    private final Path directory;

    public TextFileReportExporter(Path directory) {
        this.directory = directory;
    }

    @Override
    public Path export(MonthlyReport report, String formattedText) {
        try {
            Files.createDirectories(directory);
            Path file = directory.resolve("report-" + report.month() + ".txt");
            Files.writeString(file, formattedText);
            return file;
        } catch (IOException e) {
            throw new ReportExportException("Could not write report: " + e.getMessage());
        }
    }
}
