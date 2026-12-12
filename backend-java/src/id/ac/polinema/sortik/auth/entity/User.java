package id.ac.polinema.sortik.auth.entity;

public abstract class User {
    private final long id;
    private final String nama, email, peran;

    protected User(long id, String nama, String email, String peran) {
        this.id = id;
        this.nama = nama;
        this.email = email;
        this.peran = peran;
    }

    public long getId(){
        return id;
    }

    public String nama(){
        return nama;
    }

    public String email(){
        return email;
    }

    public String peran(){
        return peran;
    }

    public abstract boolean bolehLihatSemuaPesanan();
    public abstract boolean bolehKelolaToko();
    public abstract boolean bolehKelolaPengguna();
    public abstract String label();
}
