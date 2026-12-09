package id.ac.polinema.sortik.auth.entity;

public class Staff extends User {
    public Staff(long id, String nama, String email) {
        super(id, nama, email, "staff");
    }

    @Override public boolean bolehLihatSemuaPesanan(){
        return true;
    }
    
    @Override public boolean bolehKelolaToko(){
        return false;
    }

    @Override public boolean bolehKelolaPengguna(){
        return false;
    }

    @Override public String label(){
        return "Staff";
    }
}
