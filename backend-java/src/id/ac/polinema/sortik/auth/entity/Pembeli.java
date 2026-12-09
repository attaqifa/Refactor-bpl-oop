package id.ac.polinema.sortik.auth.entity;

public class Pembeli extends User {
    public Pembeli(long id, String nama, String email) {
        super(id, nama, email, "pembeli");
    }

    @Override 
    public boolean bolehLihatSemuaPesanan(){
        return false;
    }

    @Override 
    public boolean bolehKelolaToko(){
        return false;
    }

    @Override 
    public boolean bolehKelolaPengguna(){
        return false;
    }

    @Override 
    public String label(){
        return "Pembeli";
    }
}
