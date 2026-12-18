package id.ac.polinema.sortik.core;

// Error milik aplikasi, pesannya ditampilkan ke pengguna
public class AppException extends RuntimeException{
    
    public AppException(String message){
        super(message);
    }
    // Dipakai kalau ada error lain yang menjadi penyebabnya
    public AppException(String message, Throwable cause) {
        super(message, cause);
    }
}
