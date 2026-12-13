package id.ac.polinema.sortik.auth.mail;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

// pengirim email simulasi yang menyimpan pesan ke file
public class FileMailSender implements MailSender {
    private final Path folderTujuan;

    // kalo folder ga ditentukan, pesan disimpan di folder email
    public FileMailSender(){
        this(Path.of("email"));
    }

    public FileMailSender(Path folderTujuan){
        this.folderTujuan = folderTujuan;
    }

    @Override
    // nyimpan isi email simulasi ke dalam file teks
    public void kirim(String penerima, String judulPesan, String isiPesan){
        try {
            Files.createDirectories(folderTujuan);
            String namaAman = penerima.replaceAll("[^a-zA-Z0-9._-]", "_");
            String isiBerkas = "Kepada: " + penerima + "\nSubjek: " + judulPesan + "\nWaktu: "
                    + LocalDateTime.now() + "\n\n" + isiPesan;
            Files.writeString(folderTujuan.resolve(namaAman + "-reset.txt"), isiBerkas, StandardCharsets.UTF_8);
        } catch (IOException kesalahan) {
            throw new IllegalStateException("Gagal menyimpan email simulasi.", kesalahan);
        }
    }
}
