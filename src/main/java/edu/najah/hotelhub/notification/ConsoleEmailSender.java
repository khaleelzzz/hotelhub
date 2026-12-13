package edu.najah.hotelhub.notification;

import edu.najah.hotelhub.model.Email;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Pretend email gateway: prints and remembers each message. */
public class ConsoleEmailSender implements EmailSender {

    private final PrintStream out;
    private final List<SentMessage> sent = new ArrayList<>();

    public ConsoleEmailSender(PrintStream out) {
        this.out = out;
    }

    @Override
    public void send(Email to, String subject, String body) {
        SentMessage message = new SentMessage("EMAIL", to.value(), subject + " - " + body);
        sent.add(message);
        out.println("  " + message);
    }

    public List<SentMessage> sent() {
        return Collections.unmodifiableList(sent);
    }
}
