package id.ac.polinema.sortik.auth.entity;

public class Session {
    private User pengguna;

    public void masuk(User pengguna){
        this.pengguna = pengguna;
    }

    public void keluar(){
        pengguna = null;
    }

    public boolean sudahMasuk(){
        return pengguna != null;
    }

    public User getUser(){
        return pengguna;
    }
}
