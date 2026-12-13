package edu.najah.hotelhub.app;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Settings read from hotelhub.properties (with defaults). */
public record AppConfig(String paymentProvider, String pricingPolicy, Path roomsFile, Path reportsDir) {

    public static AppConfig load(Path file) {
        Properties p = new Properties();
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                p.load(reader);
            } catch (IOException e) {
                System.err.println("Could not read " + file + ", using defaults: " + e.getMessage());
            }
        }
        return new AppConfig(
                p.getProperty("payment.provider", "globalpay").trim(),
                p.getProperty("pricing.policy", "standard").trim(),
                Path.of(p.getProperty("rooms.file", "rooms.txt").trim()),
                Path.of(p.getProperty("reports.dir", "reports").trim()));
    }

    public AppConfig withPaymentProvider(String provider) {
        return new AppConfig(provider, pricingPolicy, roomsFile, reportsDir);
    }
}
