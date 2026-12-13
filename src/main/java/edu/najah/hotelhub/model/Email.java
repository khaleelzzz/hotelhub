package edu.najah.hotelhub.model;

import edu.najah.hotelhub.exception.InvalidEmailException;

import java.util.regex.Pattern;

/** Immutable, validated email address. */
public final class Email {

    private static final Pattern FORMAT =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");

    private final String value;

    private Email(String value) {
        this.value = value;
    }

    public static Email of(String raw) {
        String trimmed = raw == null ? "" : raw.trim();
        if (!FORMAT.matcher(trimmed).matches()) {
            throw new InvalidEmailException(raw);
        }
        return new Email(trimmed.toLowerCase());
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return o != null && getClass() == o.getClass() && value.equals(((Email) o).value);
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
