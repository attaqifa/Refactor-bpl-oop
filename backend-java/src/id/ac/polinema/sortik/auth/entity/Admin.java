package id.ac.polinema.sortik.auth.entity;

public class Admin extends User {
    public Admin(long id, String nama, String email) {
        super(id, nama, email, "admin");
    }

    @Override 
    public boolean bolehLihatSemuaPesanan(){
        return true;
    }

    @Override
    public boolean bolehKelolaToko(){
        return true;

    }

    @Override 
    public boolean bolehKelolaPengguna(){
        return true;
    }

    @Override 
    public String label(){
        return "Admin";
    }
}
