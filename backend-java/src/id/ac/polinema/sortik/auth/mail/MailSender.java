package id.ac.polinema.sortik.auth.mail;

public interface MailSender {
    void send(String recipient, String subject, String message);
}
