package edu.najah.hotelhub.notification;

/** A message that was sent (kept so it can be shown and checked in the scenarios). */
public record SentMessage(String channel, String recipient, String text) {
    @Override
    public String toString() {
        return "[" + channel + " -> " + recipient + "] " + text;
    }
}
