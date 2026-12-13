package edu.najah.hotelhub.notification;

import edu.najah.hotelhub.model.Email;

public interface EmailSender {
    void send(Email to, String subject, String body);
}
