package edu.najah.hotelhub.model;

/** Name of a lifecycle state, used for display and reports. Behaviour lives in the State classes. */
public enum BookingStatus {
    PENDING,
    CONFIRMED,
    CHECKED_IN,
    CHECKED_OUT,
    CANCELLED,
    NO_SHOW
}
