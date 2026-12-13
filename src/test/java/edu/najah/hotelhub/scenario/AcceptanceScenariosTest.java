package edu.najah.hotelhub.scenario;

import edu.najah.hotelhub.app.AppConfig;
import edu.najah.hotelhub.app.CompositionRoot;
import org.junit.jupiter.api.Test;

import java.io.PrintStream;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AcceptanceScenariosTest {

    @Test
    void everyAppendixAScenarioPasses() {
        AppConfig config = new AppConfig("globalpay", "standard", Path.of("rooms.txt"), Path.of("target", "reports"));
        AcceptanceScenarios scenarios = new AcceptanceScenarios(
                (provider, today, out) -> CompositionRoot.assemble(config.withPaymentProvider(provider), today, out),
                new PrintStream(PrintStream.nullOutputStream()));
        assertTrue(scenarios.runAll());
    }
}
