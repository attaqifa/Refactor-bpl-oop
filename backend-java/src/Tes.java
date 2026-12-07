import id.ac.polinema.sortik.core.Env;

public class Tes {
    public static void main(String[] args) {
        Env env = new Env(".env");
        System.out.println(env.get("DB_HOST"));
        System.out.println(env.get("DB_PORT", "5432"));
        System.out.println(env.get("TIDAK_ADA"));
    }
}