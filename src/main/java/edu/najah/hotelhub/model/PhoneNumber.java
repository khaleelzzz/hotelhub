package edu.najah.hotelhub.model;

import edu.najah.hotelhub.exception.InvalidPhoneNumberException;

import java.util.regex.Pattern;

/** Immutable, validated phone number. */
public final class PhoneNumber {

    private static final Pattern FORMAT = Pattern.compile("^\\+?[0-9][0-9 -]{6,18}[0-9]$");

    private final String value;

    private PhoneNumber(String value) {
        this.value = value;
    }

    public static PhoneNumber of(String raw) {
        String trimmed = raw == null ? "" : raw.trim();
        if (!FORMAT.matcher(trimmed).matches()) {
            throw new InvalidPhoneNumberException(raw);
        }
        return new PhoneNumber(trimmed);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return o != null && getClass() == o.getClass() && value.equals(((PhoneNumber) o).value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value;
    }
}
