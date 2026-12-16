package id.ac.polinema.sortik.auth.service;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import org.bouncycastle.crypto.generators.Argon2BytesGenerator;
import org.bouncycastle.crypto.params.Argon2Parameters;

// class ini menjalankan hashing kata sandi dengan argon2id
public class Argon2PasswordHasher implements PasswordHasher {
    // pengaturan argon2id disamakan dengan format hash di database
    private static final int MEMORI_KB = 65536, JUMLAH_PENGULANGAN = 4, TINGKAT_PARALEL = 1, PANJANG_GARAM = 16, PANJANG_HASH = 32;
    private final SecureRandom angkaAcak = new SecureRandom();

    @Override
    // membuat salt acak lalu menghasilkan hash kata sandi
    public String buatHash(String kataSandi) {
        byte[] garam = new byte[PANJANG_GARAM];
        angkaAcak.nextBytes(garam);
        byte[] buatHash = hashArgon2(kataSandi, garam, MEMORI_KB, JUMLAH_PENGULANGAN, TINGKAT_PARALEL, PANJANG_HASH);
        return "$argon2id$v=19$m=" + MEMORI_KB + ",t=" + JUMLAH_PENGULANGAN + ",p=" + TINGKAT_PARALEL
                + "$" + Base64.getEncoder().withoutPadding().encodeToString(garam)
                + "$" + Base64.getEncoder().withoutPadding().encodeToString(buatHash);
    }

    @Override
    // memeriksa hash yang tersimpan dengan kata sandi yang dimasukkan
    public boolean cekHash(String kataSandi, String hashTersimpan) {
        try {
            String[] bagianHash = hashTersimpan.split("\\$");
            if (bagianHash.length != 6 || !"argon2id".equals(bagianHash[1]) || !"v=19".equals(bagianHash[2])) return false;
            String[] daftarParameter = bagianHash[3].split(",");
            int memoriKb = Integer.parseInt(daftarParameter[0].substring(2));
            int jumlahPengulangan = Integer.parseInt(daftarParameter[1].substring(2));
            int tingkatParalel = Integer.parseInt(daftarParameter[2].substring(2));
            byte[] garam = Base64.getDecoder().decode(bagianHash[4]);
            byte[] hashPembanding = Base64.getDecoder().decode(bagianHash[5]);
            byte[] hashHasil = hashArgon2(kataSandi, garam, memoriKb, jumlahPengulangan, tingkatParalel, hashPembanding.length);
            return MessageDigest.isEqual(hashPembanding, hashHasil);
        } catch (RuntimeException kesalahan) {
            return false;
        }
    }

    // menjalankan proses argon2id untuk menghasilkan nilai hash
    private byte[] hashArgon2(String kataSandi, byte[] garam, int memoriKb, int jumlahPengulangan, int tingkatParalel, int panjangHash) {
        Argon2Parameters pengaturanArgon2 = new Argon2Parameters.Builder(Argon2Parameters.ARGON2_id)
                .withVersion(Argon2Parameters.ARGON2_VERSION_13)
                .withMemoryAsKB(memoriKb)
                .withIterations(jumlahPengulangan)
                .withParallelism(tingkatParalel)
                .withSalt(garam)
                .build();
        Argon2BytesGenerator pembangkitHash = new Argon2BytesGenerator();
        pembangkitHash.init(pengaturanArgon2);
        byte[] hasilHash = new byte[panjangHash];
        pembangkitHash.generateBytes(kataSandi.toCharArray(), hasilHash);
        return hasilHash;
    }
}
