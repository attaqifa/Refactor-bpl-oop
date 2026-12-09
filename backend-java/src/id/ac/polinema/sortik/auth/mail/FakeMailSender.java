package id.ac.polinema.sortik.auth.mail;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FakeMailSender implements MailSender {
    /* pengujian tanpa mengirim email. */
    private final List<String> messages = new ArrayList<>();

    @Override
    public void send(String recipient, String subject, String message){
        messages.add(recipient + " | " + subject + " | " + message);
    }

    public List<String> getMessages(){
        return Collections.unmodifiableList(messages);
    }
}
