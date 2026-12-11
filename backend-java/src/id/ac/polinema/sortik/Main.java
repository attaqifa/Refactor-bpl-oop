package id.ac.polinema.sortik;

import id.ac.polinema.sortik.order.menu.CartMenu;
import id.ac.polinema.sortik.order.repository.CartRepository;
import id.ac.polinema.sortik.order.repository.JdbcCartRepository;
import id.ac.polinema.sortik.order.service.CartService;
import id.ac.polinema.sortik.auth.entity.Session;
import id.ac.polinema.sortik.auth.mail.LogMailSender;
import id.ac.polinema.sortik.auth.menu.AuthMenu;
import id.ac.polinema.sortik.auth.repository.JdbcUserRepository;
import id.ac.polinema.sortik.auth.repository.UserRepository;
import id.ac.polinema.sortik.auth.service.Argon2PasswordHasher;
import id.ac.polinema.sortik.auth.service.AuthService;
import id.ac.polinema.sortik.auth.service.PasswordHasher;
import id.ac.polinema.sortik.auth.service.PasswordResetService;
import id.ac.polinema.sortik.catalog.menu.CategoryMenu;
import id.ac.polinema.sortik.catalog.menu.ProductMenu;
import id.ac.polinema.sortik.catalog.menu.StoreMenu;
import id.ac.polinema.sortik.catalog.repository.CategoryRepository;
import id.ac.polinema.sortik.catalog.repository.FileStorage;
import id.ac.polinema.sortik.catalog.repository.JdbcCategoryRepository;
import id.ac.polinema.sortik.catalog.repository.JdbcFileStorage;
import id.ac.polinema.sortik.catalog.repository.JdbcProductRepository;
import id.ac.polinema.sortik.catalog.repository.JdbcStoreRepository;
import id.ac.polinema.sortik.catalog.repository.ProductRepository;
import id.ac.polinema.sortik.catalog.repository.StoreRepository;
import id.ac.polinema.sortik.catalog.service.CategoryService;
import id.ac.polinema.sortik.catalog.service.FileService;
import id.ac.polinema.sortik.catalog.service.ProductService;
import id.ac.polinema.sortik.catalog.service.StoreService;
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
        AuthMenu authMenu = new AuthMenu(io, authService, resetService, session);

        // login/daftar
        authMenu.run();

        // klo udh, masuk ke menu utama
        if (session.isLoggedIn()) {
            List<Menu> menus = new ArrayList<>();

            String role = session.getUser()
                    .getRole()
                    .toLowerCase();

            switch (role) {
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

            ProductRepository productRepository = new JdbcProductRepository();
            CategoryRepository categoryRepository = new JdbcCategoryRepository();
            StoreRepository storeRepository = new JdbcStoreRepository();
            FileStorage fileStorage = new JdbcFileStorage();
            FileService fileService = new FileService(fileStorage);
            ProductService productService = new ProductService(productRepository, fileStorage);
            CategoryService categoryService = new CategoryService(categoryRepository);
            StoreService storeService = new StoreService(storeRepository, fileStorage);
            CartRepository cartRepository = new JdbcCartRepository();;
            CartService cartService = new CartService(cartRepository, productRepository);

            menus.add(new ProductMenu(io, productService, categoryService, fileService, session));
            menus.add(new CategoryMenu(io, categoryService, session));
            menus.add(new StoreMenu(io, storeService, fileService, session));
            menus.add(new CartMenu(io, cartService, productService, session));

            new MainMenu(io, menus).run();
        }

        System.out.println("Sampai jumpa");
    }    
}
