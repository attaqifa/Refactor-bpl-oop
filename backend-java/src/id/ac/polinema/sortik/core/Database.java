package id.ac.polinema.sortik.core;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
public class Database {
    private static Env env;

    public static void init(Env e) {
        env = e;
    }
    public static Connection getConnection() throws SQLException {
        String url = "jdbc:postgresql://" + env.get("DB_HOST", "localhost")
                + ":" + env.get("DB_PORT", "5432")
                + "/" + env.get("DB_NAME")
                + "?sslmode=" + env.get("DB_SSLMODE", "prefer");
        
        return DriverManager.getConnection(url, env.get("DB_USER"), env.get("DB_PASS"));
    }
}
