package edu.najah.hotelhub.model;

import edu.najah.hotelhub.model.state.BookingState;

/** Memento of a booking (and its room status) used by commands to undo an action. */
public record BookingSnapshot(BookingState state, PaymentReceipt payment, Money refundedAmount,
                              RefundReceipt refund, RoomStatus roomStatus, int version) {
}
