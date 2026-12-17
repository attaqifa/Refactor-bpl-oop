package id.ac.polinema.sortik;

import id.ac.polinema.sortik.order.menu.CartMenu;
import id.ac.polinema.sortik.order.repository.CartRepository;
import id.ac.polinema.sortik.order.repository.JdbcCartRepository;
import id.ac.polinema.sortik.order.service.CartService;
import id.ac.polinema.sortik.auth.entity.Session;
import id.ac.polinema.sortik.auth.menu.AuthMenu;
import id.ac.polinema.sortik.auth.menu.LoginMenu;
import id.ac.polinema.sortik.auth.menu.RegisterMenu;
import id.ac.polinema.sortik.auth.repository.JdbcUserRepository;
import id.ac.polinema.sortik.auth.repository.UserRepository;
import id.ac.polinema.sortik.auth.service.Argon2PasswordHasher;
import id.ac.polinema.sortik.auth.service.AuthService;
import id.ac.polinema.sortik.auth.service.PasswordHasher;
import id.ac.polinema.sortik.auth.menu.ResetPasswordMenu;
import id.ac.polinema.sortik.auth.service.PasswordResetService;
import id.ac.polinema.sortik.catalog.menu.CategoryMenu;
import id.ac.polinema.sortik.catalog.menu.ProductMenu;
import id.ac.polinema.sortik.catalog.repository.CategoryRepository;
import id.ac.polinema.sortik.catalog.repository.JdbcCategoryRepository;
import id.ac.polinema.sortik.catalog.repository.JdbcProductRepository;
import id.ac.polinema.sortik.catalog.repository.ProductRepository;
import id.ac.polinema.sortik.catalog.service.CategoryService;
import id.ac.polinema.sortik.catalog.service.ProductService;
import id.ac.polinema.sortik.core.ConsoleIO;
import id.ac.polinema.sortik.core.Database;
import id.ac.polinema.sortik.core.Env;
import id.ac.polinema.sortik.core.Menu;
import id.ac.polinema.sortik.core.MainMenu;
import id.ac.polinema.sortik.order.delivery.AmbilDiToko;
import id.ac.polinema.sortik.order.delivery.AntarKeAlamat;
import id.ac.polinema.sortik.order.delivery.DeliveryMethod;
import id.ac.polinema.sortik.order.menu.OrderMenu;
import id.ac.polinema.sortik.order.payment.KasirPayment;
import id.ac.polinema.sortik.order.payment.PaymentMethod;
import id.ac.polinema.sortik.order.payment.TransferPayment;
import id.ac.polinema.sortik.order.repository.JdbcOrderRepository;
import id.ac.polinema.sortik.order.repository.OrderRepository;
import id.ac.polinema.sortik.order.service.OrderService;
import id.ac.polinema.sortik.report.export.ReportExporter;
import id.ac.polinema.sortik.report.export.TeksReportExporter;
import id.ac.polinema.sortik.report.menu.ReportMenu;
import id.ac.polinema.sortik.report.repository.FinanceRepository;
import id.ac.polinema.sortik.report.repository.JdbcFinanceRepository;
import id.ac.polinema.sortik.report.service.FinanceReportService;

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
        PasswordResetService resetService = new PasswordResetService(userRepository, passwordHasher);

        List<Menu> menuAuth = new ArrayList<>();
        menuAuth.add(new LoginMenu(io, authService, session));
        menuAuth.add(new RegisterMenu(io, authService, session));
        menuAuth.add(new ResetPasswordMenu(io, resetService));

        AuthMenu authMenu = new AuthMenu(io, session, menuAuth);

        // login/daftar
        authMenu.run();

        // klo udh, masuk ke menu utama
        if (session.sudahMasuk()) {
            List<Menu> menus = new ArrayList<>();

            ProductRepository productRepository = new JdbcProductRepository();
            CategoryRepository categoryRepository = new JdbcCategoryRepository();
            ProductService productService = new ProductService(productRepository);
            CategoryService categoryService = new CategoryService(categoryRepository);
            CartRepository cartRepository = new JdbcCartRepository();
            CartService cartService = new CartService(cartRepository, productRepository);
            OrderRepository orderRepository = new JdbcOrderRepository();
            OrderService orderService = new OrderService(orderRepository, cartRepository, productRepository);

            List<DeliveryMethod> deliveries = List.of(new AmbilDiToko(), new AntarKeAlamat());
            List<PaymentMethod> payments = List.of(new KasirPayment(), new TransferPayment());

            menus.add(new ProductMenu(io, productService, categoryService, session));
            menus.add(new CategoryMenu(io, categoryService, session));
            menus.add(new CartMenu(io, cartService, productService, session));
            menus.add(new OrderMenu(io, orderService, session, deliveries, payments));

            if (session.getUser().bolehLihatSemuaPesanan()) {
                FinanceRepository financeRepository = new JdbcFinanceRepository();
                FinanceReportService financeReportService = new FinanceReportService(financeRepository);
                ReportExporter reportExporter = new TeksReportExporter();
                menus.add(new ReportMenu(financeReportService, reportExporter));
            }

            new MainMenu(io, menus).run();
        }

        System.out.println("Sampai jumpa");
    }    
}
