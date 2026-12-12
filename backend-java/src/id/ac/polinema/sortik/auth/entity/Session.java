package id.ac.polinema.sortik.auth.entity;

// class ini menyimpan data pengguna yang sedang masuk
public class Session {
    private User pengguna;

    // menyimpan pengguna setelah berhasil masuk
    public void masuk(User pengguna){
        this.pengguna = pengguna;
    }

    // menghapus pengguna yang sedang tersimpan di session
    public void keluar(){
        pengguna = null;
    }

    // mengecek apakah sekarang ada pengguna yang masuk
    public boolean sudahMasuk(){
        return pengguna != null;
    }

    public User getUser(){
        return pengguna;
    }
}
