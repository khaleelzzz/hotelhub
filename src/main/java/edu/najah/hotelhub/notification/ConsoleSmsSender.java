package edu.najah.hotelhub.notification;

import edu.najah.hotelhub.model.PhoneNumber;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Pretend SMS gateway: prints and remembers each message. */
public class ConsoleSmsSender implements SmsSender {

    private final PrintStream out;
    private final List<SentMessage> sent = new ArrayList<>();

    public ConsoleSmsSender(PrintStream out) {
        this.out = out;
    }

    @Override
    public void send(PhoneNumber to, String text) {
        SentMessage message = new SentMessage("SMS", to.value(), text);
        sent.add(message);
        out.println("  " + message);
    }

    public List<SentMessage> sent() {
        return Collections.unmodifiableList(sent);
    }
}
