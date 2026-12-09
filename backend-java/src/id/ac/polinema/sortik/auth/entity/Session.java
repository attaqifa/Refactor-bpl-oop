package id.ac.polinema.sortik.auth.entity;

public class Session {
    private User user;

    public void login(User user){
        this.user = user;
    }

    public void logout(){
        user = null;
    }

    public boolean isLoggedIn(){
        return user != null;
    }

    public User getUser(){
        return user;
    }
}
