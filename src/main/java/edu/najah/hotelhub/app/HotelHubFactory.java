package edu.najah.hotelhub.app;

import java.io.PrintStream;
import java.time.LocalDate;

/** Builds a fresh, fully wired HotelHub (used by the acceptance runner for isolated scenarios). */
@FunctionalInterface
public interface HotelHubFactory {
    HotelHub create(String paymentProvider, LocalDate today, PrintStream messagesOut);
}
