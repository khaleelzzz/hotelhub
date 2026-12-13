package edu.najah.hotelhub.ui;

import edu.najah.hotelhub.app.HotelHub;
import edu.najah.hotelhub.command.CancelBookingCommand;
import edu.najah.hotelhub.command.CheckInCommand;
import edu.najah.hotelhub.command.CheckOutCommand;
import edu.najah.hotelhub.command.CreateBookingCommand;
import edu.najah.hotelhub.model.Booking;
import edu.najah.hotelhub.model.BookingExtra;
import edu.najah.hotelhub.model.Guest;
import edu.najah.hotelhub.model.MembershipLevel;
import edu.najah.hotelhub.report.MonthlyReport;
import edu.najah.hotelhub.scenario.AcceptanceScenarios;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

/** Console front end with three roles. Contains no business rules. */
public class ConsoleUI {

    private final HotelHub hub;
    private final ConsoleIO io;
    private final AcceptanceScenarios scenarios;

    public ConsoleUI(HotelHub hub, ConsoleIO io, AcceptanceScenarios scenarios) {
        this.hub = hub;
        this.io = io;
        this.scenarios = scenarios;
    }

    public void run() {
        io.println("HotelHub - Nablus Grand Hotel   (today is " + today() + ")");
        new Menu("Main menu", List.of(
                new MenuAction("Receptionist", this::receptionistMenu),
                new MenuAction("Housekeeping", this::housekeepingMenu),
                new MenuAction("Manager", this::managerMenu),
                new MenuAction("Run acceptance scenarios (Appendix A)", scenarios::runAll)
        ), io).run();
        io.println("Goodbye.");
    }

    // ================================================================ receptionist

    private void receptionistMenu() {
        new Menu("Receptionist", List.of(
                new MenuAction("Register guest", this::registerGuest),
                new MenuAction("List guests", () -> hub.guests().all().forEach(io::println)),
                new MenuAction("List rooms", this::listRooms),
                new MenuAction("Create booking", this::createBooking),
                new MenuAction("List bookings", this::listBookings),
                new MenuAction("Pay booking", this::payBooking),
                new MenuAction("Check in", () -> runCommand(new CheckInCommand(hub.bookings(), askBookingId()))),
                new MenuAction("Check out", () -> runCommand(new CheckOutCommand(hub.bookings(), askBookingId()))),
                new MenuAction("Cancel booking", this::cancelBooking),
                new MenuAction("Mark no-show", this::markNoShow),
                new MenuAction("Undo last action", () -> io.success("Undone: " + hub.commandHistory().undo())),
                new MenuAction("Redo", () -> io.success("Redone: " + hub.commandHistory().redo())),
                new MenuAction("Show audit log", this::showAuditLog)
        ), io).run();
    }

    private void registerGuest() {
        String name = io.ask("Name");
        String email = io.ask("Email");
        String phone = io.ask("Phone (blank for none)");
        MembershipLevel level = MembershipLevel.valueOf(
                io.ask("Membership REGULAR/SILVER/GOLD").toUpperCase(Locale.ROOT));
        Guest guest = hub.guests().register(name, email, phone, level);
        io.success("Registered " + guest);
    }

    private void createBooking() {
        Guest guest = hub.guests().find(io.ask("Guest id (e.g. G-001)"));
        Booking.Builder request = Booking.builder()
                .guest(guest)
                .room(hub.rooms().find(io.ask("Room number")))
                .checkIn(io.askDate("Check-in"))
                .checkOut(io.askDate("Check-out"));
        for (BookingExtra extra : BookingExtra.values()) {
            if (io.confirm("Add " + extra.label() + "?")) {
                request.withExtra(extra);
            }
        }
        request.specialRequests(io.ask("Special requests (blank for none)"));
        CreateBookingCommand command = new CreateBookingCommand(hub.bookings(), request);
        runCommand(command);
        Booking booking = command.booking();
        io.println("  " + booking.quote().breakdown());
        io.println("  Policy: " + booking.quote().policyName() + "   TOTAL (incl. VAT): " + booking.total());
    }

    private void payBooking() {
        Booking booking = hub.bookings().pay(askBookingId());
        io.success("Paid " + booking.total() + " via " + booking.payment().orElseThrow().provider()
                + " - booking is " + booking.status());
    }

    private void cancelBooking() {
        CancelBookingCommand command = new CancelBookingCommand(hub.bookings(), askBookingId());
        runCommand(command);
        io.println("  Refund paid: " + command.refund());
    }

    private void markNoShow() {
        Booking booking = hub.bookings().markNoShow(askBookingId());
        io.success("Booking " + booking.id() + " is " + booking.status() + " (no refund)");
    }

    private void runCommand(edu.najah.hotelhub.command.Command command) {
        hub.commandHistory().execute(command);
        io.success(command.description());
    }

    // ================================================================ housekeeping

    private void housekeepingMenu() {
        new Menu("Housekeeping", List.of(
                new MenuAction("List open tasks", () -> printOrEmpty(hub.housekeeping().openTasks())),
                new MenuAction("List all tasks", () -> printOrEmpty(hub.housekeeping().allTasks())),
                new MenuAction("Mark room cleaned", () -> {
                    String room = io.ask("Room number");
                    hub.housekeeping().markRoomCleaned(room);
                    io.success("Room " + room + " is " + hub.rooms().find(room).status());
                }),
                new MenuAction("List rooms", this::listRooms)
        ), io).run();
    }

    // ================================================================ manager

    private void managerMenu() {
        new Menu("Manager", List.of(
                new MenuAction("Switch pricing policy", this::switchPricing),
                new MenuAction("Switch payment provider", this::switchProvider),
                new MenuAction("Monthly report (print + export)", this::monthlyReport),
                new MenuAction("Put room under maintenance", () -> {
                    hub.rooms().startMaintenance(io.ask("Room number"));
                    io.success("Done");
                }),
                new MenuAction("End room maintenance", () -> {
                    hub.rooms().endMaintenance(io.ask("Room number"));
                    io.success("Done");
                }),
                new MenuAction("Set today's date (demo clock)", this::setDate),
                new MenuAction("List bookings", this::listBookings),
                new MenuAction("Show audit log", this::showAuditLog)
        ), io).run();
    }

    private void switchPricing() {
        io.println("  Active: " + hub.pricingPolicies().active().name() + "   options: " + hub.pricingPolicies().keys());
        hub.pricingPolicies().activate(io.ask("New policy").toLowerCase(Locale.ROOT));
        io.success("New bookings now use " + hub.pricingPolicies().active().name()
                + " (existing bookings keep their price)");
    }

    private void switchProvider() {
        io.println("  Active: " + hub.paymentGateways().active().providerName() + "   options: "
                + hub.paymentGateways().keys());
        hub.paymentGateways().activate(io.ask("New provider").toLowerCase(Locale.ROOT));
        io.success("Payments now go through " + hub.paymentGateways().active().providerName());
    }

    private void monthlyReport() {
        YearMonth month;
        try {
            month = YearMonth.parse(io.ask("Month (yyyy-mm)"));
        } catch (DateTimeParseException e) {
            io.error("Use the form 2027-03");
            return;
        }
        MonthlyReport report = hub.reports().monthly(month);
        String text = hub.reportFormatter().format(report);
        io.println(text);
        Path file = hub.reportExporter().export(report, text);
        io.success("Exported to " + file.toAbsolutePath());
    }

    private void setDate() {
        LocalDate date = io.askDate("Today's date");
        hub.clock().setDate(date);
        io.success("Today is now " + today());
    }

    // ================================================================ shared

    private void listRooms() {
        hub.rooms().all().forEach(io::println);
    }

    private void listBookings() {
        printOrEmpty(hub.bookings().all());
    }

    private void showAuditLog() {
        printOrEmpty(hub.auditLog().entries());
    }

    private void printOrEmpty(List<?> items) {
        if (items.isEmpty()) {
            io.println("  (none)");
        }
        items.forEach(item -> io.println("  " + item));
    }

    private String askBookingId() {
        return io.ask("Booking id (e.g. B-0001)").toUpperCase(Locale.ROOT);
    }

    private LocalDate today() {
        return LocalDate.now(hub.clock());
    }
}
