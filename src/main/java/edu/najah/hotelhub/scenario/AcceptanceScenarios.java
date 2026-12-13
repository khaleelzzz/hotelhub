package edu.najah.hotelhub.scenario;

import edu.najah.hotelhub.app.HotelHub;
import edu.najah.hotelhub.app.HotelHubFactory;
import edu.najah.hotelhub.command.CancelBookingCommand;
import edu.najah.hotelhub.command.CheckInCommand;
import edu.najah.hotelhub.command.CheckOutCommand;
import edu.najah.hotelhub.command.CreateBookingCommand;
import edu.najah.hotelhub.exception.HotelHubException;
import edu.najah.hotelhub.model.Booking;
import edu.najah.hotelhub.model.Email;
import edu.najah.hotelhub.model.Guest;
import edu.najah.hotelhub.model.MembershipLevel;
import edu.najah.hotelhub.model.Room;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Runs every scenario of Appendix A, each on a freshly wired system with a fixed date, and prints
 * expected vs actual. Scenario dates use the year 2027.
 */
public class AcceptanceScenarios {

    private static final int YEAR = 2027;
    private static final String GLOBALPAY = "globalpay";
    private static final String PAYFAST = "payfast";

    private final HotelHubFactory factory;
    private final PrintStream out;

    public AcceptanceScenarios(HotelHubFactory factory, PrintStream out) {
        this.factory = factory;
        this.out = out;
    }

    /** @return true if every scenario passed */
    public boolean runAll() {
        List<ScenarioResult> results = new ArrayList<>();
        PrintStream realOut = System.out;
        ByteArrayOutputStream sdkNoise = new ByteArrayOutputStream();
        System.setOut(new PrintStream(sdkNoise));          // the third-party SDKs print to System.out
        try {
            scenarios().forEach(s -> results.add(s.get()));
        } finally {
            System.setOut(realOut);
        }
        print(results);
        return results.stream().allMatch(ScenarioResult::passed);
    }

    private List<Supplier<ScenarioResult>> scenarios() {
        return List.of(this::p1, this::p2, this::p3, this::p4, this::p5,
                this::y1, this::y2, this::y3,
                this::r1, this::r2, this::r3, this::r4, this::r5,
                this::l1, this::l2, this::l3, this::l4, this::l5, this::l6, this::l7, this::l8,
                this::u1, this::u2, this::u3);
    }

    // ================================================================ pricing

    private ScenarioResult p1() {
        HotelHub hub = hub(GLOBALPAY, date(2, 1));
        Booking b = book(hub, guest(hub, MembershipLevel.REGULAR, null), "Single", date(3, 10), 3);
        return check("P1", "REGULAR, Single, 3 nights, 10 Mar, no extras", "174.00", b.total().toString());
    }

    private ScenarioResult p2() {
        HotelHub hub = hub(GLOBALPAY, date(2, 1));
        Booking b = createP2(hub);
        return check("P2", "SILVER, Double, 2 nights, 5 Nov, extra bed", "231.42", b.total().toString());
    }

    private ScenarioResult p3() {
        HotelHub hub = hub(GLOBALPAY, date(2, 1));
        Booking b = createP3(hub);
        return check("P3", "GOLD, Suite, 8 nights, 1 Jul, pickup + late checkout", "1702.56", b.total().toString());
    }

    private ScenarioResult p4() {
        HotelHub hub = hub(GLOBALPAY, date(2, 1));
        hub.pricingPolicies().activate("ramadan");
        Booking b = book(hub, guest(hub, MembershipLevel.REGULAR, null), "Double", date(2, 15), 3);
        return check("P4", "Ramadan Offer; REGULAR, Double, 3 nights, 15 Feb", "266.22", b.total().toString());
    }

    private ScenarioResult p5() {
        HotelHub hub = hub(GLOBALPAY, date(2, 1));
        Booking p2 = createP2(hub);
        hub.pricingPolicies().activate("ramadan");
        String actual = p2.total() + " (policy " + p2.quote().policyName() + ")";
        return check("P5", "P2 under Standard, then switch to Ramadan; P2 total again",
                "231.42 (unchanged)", actual, p2.total().toString().equals("231.42"));
    }

    // ================================================================ payments

    private ScenarioResult y1() {
        HotelHub hub = hub(PAYFAST, date(2, 1));
        Booking b = createP1(hub);
        hub.bookings().pay(b.id());
        return check("Y1", "Pay booking P1 with PayFast", "succeeds; CONFIRMED",
                "paid via " + b.payment().orElseThrow().provider() + "; " + b.status(),
                b.status().name().equals("CONFIRMED"));
    }

    private ScenarioResult y2() {
        HotelHub hub = hub(GLOBALPAY, date(2, 1));
        Booking b = createY2(hub);
        String message = attempt(() -> hub.bookings().pay(b.id()));
        return check("Y2", "REGULAR, Suite, 20 nights, 1 Nov (" + b.total() + "); pay with GlobalPay",
                "Declined; stays PENDING; clear message", b.status() + "; " + message,
                b.status().name().equals("PENDING") && message.contains("limit")
                        && b.total().toString().equals("3784.50"));
    }

    private ScenarioResult y3() {
        HotelHub hub = hub(GLOBALPAY, date(2, 1));
        Booking b = createY2(hub);
        attempt(() -> hub.bookings().pay(b.id()));
        hub.paymentGateways().activate(PAYFAST);
        hub.bookings().pay(b.id());
        return check("Y3", "Manager switches to PayFast; pay the Y2 booking again", "succeeds; CONFIRMED",
                "paid via " + b.payment().orElseThrow().provider() + "; " + b.status(),
                b.status().name().equals("CONFIRMED"));
    }

    // ================================================================ refunds

    private ScenarioResult r1() {
        return refundScenario("R1", "P1 paid, cancelled 1 Mar (9 days before)", date(3, 1), "174.00");
    }

    private ScenarioResult r2() {
        return refundScenario("R2", "P1 paid, cancelled 6 Mar (4 days before)", date(3, 6), "87.00");
    }

    private ScenarioResult r3() {
        return refundScenario("R3", "P1 paid, cancelled 9 Mar (1 day before)", date(3, 9), "0.00");
    }

    private ScenarioResult refundScenario(String id, String text, LocalDate cancelOn, String expected) {
        HotelHub hub = hub(GLOBALPAY, date(2, 1));
        Booking b = createP1(hub);
        hub.bookings().pay(b.id());
        hub.clock().setDate(cancelOn);
        String refund = hub.bookings().cancel(b.id()).toString();
        return check(id, text, expected, refund);
    }

    private ScenarioResult r4() {
        HotelHub hub = hub(GLOBALPAY, date(2, 1));
        Booking b = createP3(hub);
        hub.bookings().pay(b.id());
        hub.clock().setDate(date(6, 30));
        return check("R4", "P3 (GOLD) cancelled 1 day before check-in", "1702.56",
                hub.bookings().cancel(b.id()).toString());
    }

    private ScenarioResult r5() {
        HotelHub hub = hub(GLOBALPAY, date(2, 1));
        Booking b = createP1(hub);
        String refund = hub.bookings().cancel(b.id()).toString();
        String actual = b.status() + "; refund " + refund + "; refund issued: " + b.refund().isPresent();
        return check("R5", "Cancel a PENDING (unpaid) booking", "Cancelled; no refund needed", actual,
                b.status().name().equals("CANCELLED") && b.refund().isEmpty());
    }

    // ================================================================ rooms and lifecycle

    private ScenarioResult l1() {
        HotelHub hub = hub(GLOBALPAY, date(2, 1));
        Guest g = guest(hub, MembershipLevel.REGULAR, null);
        bookRoom(hub, g, "201", date(3, 10), date(3, 13));
        String result = attempt(() -> bookRoom(hub, g, "201", date(3, 12), date(3, 14)));
        return check("L1", "201 booked 10-13 Mar; new booking 12-14 Mar", "Rejected: room not available",
                result, result.startsWith("Rejected") && result.contains("not available"));
    }

    private ScenarioResult l2() {
        HotelHub hub = hub(GLOBALPAY, date(2, 1));
        Guest g = guest(hub, MembershipLevel.REGULAR, null);
        bookRoom(hub, g, "201", date(3, 10), date(3, 13));
        String result = attempt(() -> bookRoom(hub, g, "201", date(3, 13), date(3, 15)));
        return check("L2", "201 booked 10-13 Mar; new booking 13-15 Mar", "Accepted", result);
    }

    private ScenarioResult l3() {
        HotelHub hub = hub(GLOBALPAY, date(2, 1));
        Guest g = guest(hub, MembershipLevel.REGULAR, null);
        String result = attempt(() -> bookRoom(hub, g, "302", date(3, 10), date(3, 12)));
        return check("L3", "Book room 302 (MAINTENANCE in rooms.txt)", "Rejected with a clear message",
                result, result.contains("MAINTENANCE"));
    }

    private ScenarioResult l4() {
        HotelHub hub = hub(GLOBALPAY, date(2, 1));
        Booking b = createP1(hub);
        hub.clock().setDate(date(3, 10));
        String result = attempt(() -> hub.commandHistory().execute(new CheckInCommand(hub.bookings(), b.id())));
        return check("L4", "Check in a PENDING booking", "Rejected: invalid state transition", result,
                result.contains("Invalid state transition") && b.status().name().equals("PENDING"));
    }

    private ScenarioResult l5() {
        HotelHub hub = hub(GLOBALPAY, date(3, 1));
        Booking b = fullFlow(hub);
        boolean taskCreated = hub.housekeeping().openTasks().size() == 1;
        int emails = hub.emailOutbox().sent().size();
        int sms = hub.smsOutbox().sent().size();
        long auditEvents = hub.auditLog().entries().stream().filter(e -> e.category().equals("EVENT")).count();
        String actual = b.status() + "; room " + b.room().status() + "; task " + (taskCreated ? "created" : "MISSING")
                + "; " + emails + " emails + " + sms + " SMS; " + auditEvents + " audit events";
        return check("L5", "book -> pay -> check in -> check out",
                "CHECKED_OUT; DIRTY; task; notified each step; audited", actual,
                b.status().name().equals("CHECKED_OUT") && b.room().status().name().equals("DIRTY")
                        && taskCreated && emails == 4 && sms == 4 && auditEvents == 4);
    }

    private ScenarioResult l6() {
        HotelHub hub = hub(GLOBALPAY, date(3, 1));
        Booking b = fullFlow(hub);
        hub.housekeeping().markRoomCleaned(b.room().number());
        String taskStatus = hub.housekeeping().allTasks().get(0).status().name();
        return check("L6", "Housekeeping marks the L5 room cleaned", "AVAILABLE; task completed",
                b.room().status() + "; task " + taskStatus,
                b.room().status().name().equals("AVAILABLE") && taskStatus.equals("COMPLETED"));
    }

    private ScenarioResult l7() {
        HotelHub hub = hub(GLOBALPAY, date(2, 1));
        Booking b = book(hub, guest(hub, MembershipLevel.REGULAR, null), "Single", date(3, 10), 3);
        hub.bookings().pay(b.id());
        boolean confirmEmail = hub.emailOutbox().sent().stream().anyMatch(m -> m.text().contains("confirmed"));
        int sms = hub.smsOutbox().sent().size();
        return check("L7", "Guest without phone confirms a booking", "Email sent; no SMS sent",
                "confirmation email " + (confirmEmail ? "sent" : "NOT sent") + "; " + sms + " SMS",
                confirmEmail && sms == 0);
    }

    private ScenarioResult l8() {
        String result = attempt(() -> Email.of("ahmad.mail.com"));
        return check("L8", "Create a guest with email \"ahmad.mail.com\"", "Rejected: invalid email", result,
                result.contains("Invalid email"));
    }

    // ================================================================ undo / redo

    private ScenarioResult u1() {
        HotelHub hub = hub(GLOBALPAY, date(3, 1));
        Booking b = fullFlow(hub);
        hub.commandHistory().undo();
        int openTasks = hub.housekeeping().openTasks().size();
        return check("U1", "After L5: undo the check-out", "CHECKED_IN; OCCUPIED; task removed",
                b.status() + "; " + b.room().status() + "; open tasks " + openTasks,
                b.status().name().equals("CHECKED_IN") && b.room().status().name().equals("OCCUPIED") && openTasks == 0);
    }

    private ScenarioResult u2() {
        HotelHub hub = hub(GLOBALPAY, date(3, 1));
        Booking b = fullFlow(hub);
        hub.commandHistory().undo();
        hub.commandHistory().redo();
        int openTasks = hub.housekeeping().openTasks().size();
        return check("U2", "Redo after U1", "CHECKED_OUT; DIRTY; task created again",
                b.status() + "; " + b.room().status() + "; open tasks " + openTasks,
                b.status().name().equals("CHECKED_OUT") && b.room().status().name().equals("DIRTY") && openTasks == 1);
    }

    private ScenarioResult u3() {
        HotelHub hub = hub(GLOBALPAY, date(2, 1));
        Booking b = createP1(hub);
        hub.bookings().pay(b.id());
        hub.clock().setDate(date(3, 1));
        CancelBookingCommand cancel = new CancelBookingCommand(hub.bookings(), b.id());
        hub.commandHistory().execute(cancel);
        String result = attempt(hub.commandHistory()::undo);
        return check("U3", "Cancel P1 on 1 Mar (refund " + cancel.refund() + " paid), then undo",
                "Refused; message explains why", result + " -> still " + b.status(),
                result.startsWith("Rejected") && result.contains("refund") && b.status().name().equals("CANCELLED"));
    }

    // ================================================================ helpers

    private Booking fullFlow(HotelHub hub) {
        Guest g = guest(hub, MembershipLevel.REGULAR, "+970599123456");
        CreateBookingCommand create = new CreateBookingCommand(hub.bookings(), Booking.builder()
                .guest(g).room(firstRoom(hub, "Double")).checkIn(date(3, 10)).checkOut(date(3, 13)));
        hub.commandHistory().execute(create);
        String id = create.booking().id();
        hub.bookings().pay(id);
        hub.clock().setDate(date(3, 10));
        hub.commandHistory().execute(new CheckInCommand(hub.bookings(), id));
        hub.clock().setDate(date(3, 13));
        hub.commandHistory().execute(new CheckOutCommand(hub.bookings(), id));
        return create.booking();
    }

    private Booking createP1(HotelHub hub) {
        return book(hub, guest(hub, MembershipLevel.REGULAR, null), "Single", date(3, 10), 3);
    }

    private Booking createP2(HotelHub hub) {
        return hub.bookings().create(Booking.builder().guest(guest(hub, MembershipLevel.SILVER, null))
                .room(firstRoom(hub, "Double")).checkIn(date(11, 5)).checkOut(date(11, 7)).withExtraBed());
    }

    private Booking createP3(HotelHub hub) {
        return hub.bookings().create(Booking.builder().guest(guest(hub, MembershipLevel.GOLD, null))
                .room(firstRoom(hub, "Suite")).checkIn(date(7, 1)).checkOut(date(7, 9))
                .withAirportPickup().withLateCheckout());
    }

    private Booking createY2(HotelHub hub) {
        return book(hub, guest(hub, MembershipLevel.REGULAR, null), "Suite", date(11, 1), 20);
    }

    private Booking book(HotelHub hub, Guest guest, String roomType, LocalDate checkIn, int nights) {
        return hub.bookings().create(Booking.builder().guest(guest).room(firstRoom(hub, roomType))
                .checkIn(checkIn).checkOut(checkIn.plusDays(nights)));
    }

    private Booking bookRoom(HotelHub hub, Guest guest, String room, LocalDate in, LocalDate out) {
        return hub.bookings().create(Booking.builder().guest(guest).room(hub.rooms().find(room))
                .checkIn(in).checkOut(out));
    }

    /** Scenario set-up only: picks the first bookable room of a type. */
    private Room firstRoom(HotelHub hub, String typeName) {
        return hub.rooms().all().stream()
                .filter(r -> r.typeName().equals(typeName) && r.status().isBookable())
                .findFirst().orElseThrow();
    }

    private Guest guest(HotelHub hub, MembershipLevel level, String phone) {
        return hub.guests().register(level + " Guest", level.name().toLowerCase() + "@mail.com", phone, level);
    }

    private HotelHub hub(String provider, LocalDate today) {
        return factory.create(provider, today, new PrintStream(PrintStream.nullOutputStream()));
    }

    private static LocalDate date(int month, int day) {
        return LocalDate.of(YEAR, month, day);
    }

    private static String attempt(Runnable action) {
        try {
            action.run();
            return "Accepted";
        } catch (HotelHubException e) {
            return "Rejected: " + e.getMessage();
        }
    }

    private static ScenarioResult check(String id, String scenario, String expected, String actual) {
        return check(id, scenario, expected, actual, expected.equals(actual));
    }

    private static ScenarioResult check(String id, String scenario, String expected, String actual, boolean passed) {
        return new ScenarioResult(id, scenario, expected, actual, passed);
    }

    private void print(List<ScenarioResult> results) {
        out.println();
        out.println("ACCEPTANCE SCENARIOS (Appendix A) - dates in " + YEAR);
        out.println("-".repeat(100));
        for (ScenarioResult r : results) {
            out.printf("%-3s %-4s %s%n", r.id(), r.passed() ? "PASS" : "FAIL", r.scenario());
            out.printf("         expected: %s%n", r.expected());
            out.printf("         actual  : %s%n", r.actual());
        }
        long passed = results.stream().filter(ScenarioResult::passed).count();
        out.println("-".repeat(100));
        out.println(passed + " / " + results.size() + " scenarios passed");
    }
}
