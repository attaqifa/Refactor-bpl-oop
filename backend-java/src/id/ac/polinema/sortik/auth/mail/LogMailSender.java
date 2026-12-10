package id.ac.polinema.sortik.auth.mail;

public class LogMailSender implements MailSender {
    @Override
    public void kirim(String penerima, String judulPesan, String isiPesan) {
        System.out.println("\n=== EMAIL SIMULASI ===");
        System.out.println("Kepada : " + penerima);
        System.out.println("Subjek : " + judulPesan);
        System.out.println(isiPesan);
        System.out.println("======================\n");
    }
}
