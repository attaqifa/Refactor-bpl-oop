package id.ac.polinema.sortik;

import id.ac.polinema.sortik.core.ConsoleIO;
import id.ac.polinema.sortik.core.Database;
import id.ac.polinema.sortik.core.Env;
import id.ac.polinema.sortik.core.Menu;
import id.ac.polinema.sortik.core.MainMenu;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Database.init(new Env(".env"));

        ConsoleIO io = new ConsoleIO();

        List<Menu> menus = new ArrayList<>();
        // Setiap anggota menambahkan menunya di sini:
        //menus.add(new CatalogMenu(io));

        new MainMenu(io, menus).run();
        System.out.println("Sampai jumpa");
    }    
}
