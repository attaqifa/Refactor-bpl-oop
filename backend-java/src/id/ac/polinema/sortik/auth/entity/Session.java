package id.ac.polinema.sortik.auth.entity;

// class ini menyimpan data pengguna yang sedang login
public class Session {
    private User user;

    // menyimpan pengguna setelah berhasil login
    public void login(User user){
        this.user = user;
    }

    // menghapus pengguna yang sedang tersimpan di session
    public void logout(){
        user = null;
    }

    // mengecek apakah sekarang ada pengguna yang login
    public boolean isLoggedIn(){
        return user != null;
    }

    public User getUser(){
        return user;
    }
}
