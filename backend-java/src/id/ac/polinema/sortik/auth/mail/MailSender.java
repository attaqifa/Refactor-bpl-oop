package id.ac.polinema.sortik.auth.mail;

public interface MailSender {
    void kirim(String penerima, String judulPesan, String isiPesan);
}
