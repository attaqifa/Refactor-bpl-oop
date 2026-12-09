package id.ac.polinema.sortik.auth.entity;

public abstract class User {
    private final long id;
    private final String nama, email, role;

    protected User(long id, String nama, String email, String role) {
        this.id = id;
        this.nama = nama;
        this.email = email;
        this.role = role;
    }

    public long getId(){
        return id;
    }

    public String getNama(){
        return nama;
    }

    public String getEmail(){
        return email;
    }

    public String getRole(){
        return role;
    }

    public abstract boolean bolehLihatSemuaPesanan();
    public abstract boolean bolehKelolaToko();
    public abstract boolean bolehKelolaPengguna();
    public abstract String label();
}
