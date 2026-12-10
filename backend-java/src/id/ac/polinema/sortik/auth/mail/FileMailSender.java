package id.ac.polinema.sortik.auth.mail;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

// pengirim email simulasi yang menyimpan pesan ke file
public class FileMailSender implements MailSender {
    private final Path directory;

    // kalo folder ga ditentukan, pesan disimpan di folder email
    public FileMailSender(){
        this(Path.of("email"));
    }

    public FileMailSender(Path directory){
        this.directory = directory;
    }

    @Override
    // nyimpan isi email simulasi ke dalam file teks
    public void send(String recipient, String subject, String message){
        try {
            Files.createDirectories(directory);
            String safeName = recipient.replaceAll("[^a-zA-Z0-9._-]", "_");
            String content = "Kepada: " + recipient + "\nSubjek: " + subject + "\nWaktu: "
                    + LocalDateTime.now() + "\n\n" + message;
            Files.writeString(directory.resolve(safeName + "-reset.txt"), content, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Gagal menyimpan email simulasi.", e);
        }
    }
}
