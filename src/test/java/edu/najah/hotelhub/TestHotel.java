package edu.najah.hotelhub;

import edu.najah.hotelhub.app.AppConfig;
import edu.najah.hotelhub.app.CompositionRoot;
import edu.najah.hotelhub.app.HotelHub;
import edu.najah.hotelhub.model.Booking;
import edu.najah.hotelhub.model.Guest;
import edu.najah.hotelhub.model.MembershipLevel;

import java.io.PrintStream;
import java.nio.file.Path;
import java.time.LocalDate;

/** Builds a fully wired system for tests, reading the real rooms.txt. */
public final class TestHotel {

    private TestHotel() {
    }

    public static HotelHub create(String provider, LocalDate today) {
        AppConfig config = new AppConfig(provider, "standard", Path.of("rooms.txt"), Path.of("target", "reports"));
        return CompositionRoot.assemble(config, today, new PrintStream(PrintStream.nullOutputStream()));
    }

    public static Guest guest(HotelHub hub, MembershipLevel level) {
        return hub.guests().register("Test " + level, level.name().toLowerCase() + "@test.com", null, level);
    }

    public static Booking.Builder request(HotelHub hub, Guest guest, String room, LocalDate in, LocalDate out) {
        return Booking.builder().guest(guest).room(hub.rooms().find(room)).checkIn(in).checkOut(out);
    }

    public static LocalDate d(int month, int day) {
        return LocalDate.of(2027, month, day);
    }
}
