package edu.najah.hotelhub.notification;

import edu.najah.hotelhub.model.PhoneNumber;

public interface SmsSender {
    void send(PhoneNumber to, String text);
}
