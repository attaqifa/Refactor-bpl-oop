package id.ac.polinema.sortik.auth.mail;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FakeMailSender implements MailSender {
    /* pengujian tanpa mengirim email. */
    private final List<String> daftarPesan = new ArrayList<>();

    @Override
    public void kirim(String penerima, String judulPesan, String isiPesan){
        daftarPesan.add(penerima + " | " + judulPesan + " | " + isiPesan);
    }

    public List<String> ambilPesan(){
        return Collections.unmodifiableList(daftarPesan);
    }
}
