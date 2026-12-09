package id.ac.polinema.sortik.auth.mail;

public class LogMailSender implements MailSender {
    @Override
    public void send(String recipient, String subject, String message) {
        System.out.println("\n=== EMAIL SIMULASI ===");
        System.out.println("Kepada : " + recipient);
        System.out.println("Subjek : " + subject);
        System.out.println(message);
        System.out.println("======================\n");
    }
}
