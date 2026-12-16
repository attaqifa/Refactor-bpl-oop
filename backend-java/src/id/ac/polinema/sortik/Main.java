package id.ac.polinema.sortik;

import id.ac.polinema.sortik.auth.entity.Session;
import id.ac.polinema.sortik.auth.mail.LogMailSender;
import id.ac.polinema.sortik.auth.menu.AuthMenu;
import id.ac.polinema.sortik.auth.menu.LoginMenu;
import id.ac.polinema.sortik.auth.menu.RegisterMenu;
import id.ac.polinema.sortik.auth.menu.ResetPasswordMenu;
import id.ac.polinema.sortik.auth.repository.JdbcUserRepository;
import id.ac.polinema.sortik.auth.repository.UserRepository;
import id.ac.polinema.sortik.auth.service.Argon2PasswordHasher;
import id.ac.polinema.sortik.auth.service.AuthService;
import id.ac.polinema.sortik.auth.service.PasswordHasher;
import id.ac.polinema.sortik.auth.service.PasswordResetService;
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

        Session session = new Session();

        UserRepository userRepository = new JdbcUserRepository();
        PasswordHasher passwordHasher = new Argon2PasswordHasher();

        AuthService authService = new AuthService(userRepository, passwordHasher);
        PasswordResetService resetService = new PasswordResetService(userRepository, new LogMailSender(), passwordHasher);

        List<Menu> menuAuth = new ArrayList<>();
        menuAuth.add(new LoginMenu(io, authService, session));
        menuAuth.add(new RegisterMenu(io, authService, session));
        menuAuth.add(new ResetPasswordMenu(io, resetService));

        AuthMenu authMenu = new AuthMenu(io, session, menuAuth);
        authMenu.run();

        // klo udh, masuk ke menu utama
        if (session.sudahMasuk()) {
            List<Menu> menus = new ArrayList<>();

            String peran = session.getUser().peran().toLowerCase();

            switch (peran) {
                case "pembeli":
                    // menu
                    break;
                case "staff":
                    // menu
                    break;
                case "admin":
                    // menu
                    break;
                default:
                    System.out.println("Role pengguna tidak dikenali.");
                    return;
            }
<<<<<<< Updated upstream
        // Setiap anggota menambahkan menunya di sini:
        //menus.add(new CatalogMenu(io));
=======

            ProductRepository productRepository = new JdbcProductRepository();
            CategoryRepository categoryRepository = new JdbcCategoryRepository();
            StoreRepository storeRepository = new JdbcStoreRepository();
            FileStorage fileStorage = new JdbcFileStorage();
            FileService fileService = new FileService(fileStorage);
            ProductService productService = new ProductService(productRepository, fileStorage);
            CategoryService categoryService = new CategoryService(categoryRepository);
            StoreService storeService = new StoreService(storeRepository, fileStorage);
            CartRepository cartRepository = new JdbcCartRepository();
            CartService cartService = new CartService(cartRepository, productRepository);

            menus.add(new ProductMenu(io, productService, categoryService, fileService, session));
            menus.add(new CategoryMenu(io, categoryService, session));
            menus.add(new StoreMenu(io, storeService, fileService, session));
            menus.add(new CartMenu(io, cartService, productService, session));
>>>>>>> Stashed changes

            new MainMenu(io, menus).run();
        }

        System.out.println("Sampai jumpa");
    }    
}
