package edu.najah.hotelhub.app;

import edu.najah.hotelhub.scenario.AcceptanceScenarios;
import edu.najah.hotelhub.ui.ConsoleIO;
import edu.najah.hotelhub.ui.ConsoleUI;

import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Scanner;

/**
 * Composition root entry point.
 * Usage: java ... Main            (interactive menu)
 *        java ... Main --scenarios (run Appendix A and exit)
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        AppConfig config = AppConfig.load(Path.of("hotelhub.properties"));
        HotelHubFactory factory = (provider, today, out) ->
                CompositionRoot.assemble(config.withPaymentProvider(provider), today, out);
        AcceptanceScenarios scenarios = new AcceptanceScenarios(factory, System.out);

        if (args.length > 0 && args[0].equals("--scenarios")) {
            boolean allPassed = scenarios.runAll();
            System.exit(allPassed ? 0 : 1);
        }
        HotelHub hub = CompositionRoot.assemble(config, LocalDate.now(Clock.systemDefaultZone()), System.out);
        new ConsoleUI(hub, new ConsoleIO(new Scanner(System.in), System.out), scenarios).run();
    }
}
