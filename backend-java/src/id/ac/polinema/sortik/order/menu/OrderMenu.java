package id.ac.polinema.sortik.order.menu;

import id.ac.polinema.sortik.core.Menu;
import id.ac.polinema.sortik.core.ConsoleIO;
import id.ac.polinema.sortik.auth.entity.Session;
import id.ac.polinema.sortik.order.service.OrderService;
import id.ac.polinema.sortik.order.entity.Order;
import id.ac.polinema.sortik.order.delivery.DeliveryMethod;
import id.ac.polinema.sortik.core.AppException;
import id.ac.polinema.sortik.order.payment.PaymentMethod;
import java.util.List;

// Tampilan pesanan di terminal
public class OrderMenu implements Menu {
    private final ConsoleIO io;
    private final OrderService orders;
    private final Session session;
    private final List<DeliveryMethod> deliveries;
    private final List<PaymentMethod> payments;

    // Semua kebutuhan dikirim dari Main, termasuk pilihan pengiriman dan pembayaran
    public OrderMenu(ConsoleIO io, OrderService orders, Session session,
                     List<DeliveryMethod> deliveries, List<PaymentMethod> payments) {
        this.io = io;
        this.orders = orders;
        this.session = session;
        this.deliveries = deliveries;
        this.payments = payments;
    }
    
    // Nama yang tampil di menu utama
    @Override
    public String title() {
        return "Pesanan";
    }

    // Menampilkan pilihan sesuai peran pengguna sampai memilih 0
    @Override
    public void run() {
        boolean staff = session.getUser().bolehLihatSemuaPesanan();
        long userId = session.getUser().getId();
        boolean running = true;
        while (running) {
            System.out.println("=== Pesanan ===");
            System.out.println("1. Lihat Pesanan");
            if (staff) {
                System.out.println("2. Konfirmasi bayar");
                System.out.println("3. Majukan status");
            } else {
                System.out.println("2. Checkout");
            }
            System.out.println("0. Kembali");
            int choice = io.readInt("Pilih : ");
            try {
                if (choice == 0) {
                    running = false;
                } else if (choice == 1) {
                    show(staff ? orders.findAll() : orders.findByUser(userId));
                } else if (choice == 2 && staff) {
                    orders.konfirmasiBayar(io.readInt("ID pesanan: "));
                    System.out.println("Pembayaran dikonfirmasi.");
                } else if (choice == 3 && staff) {
                    orders.majuStatus(io.readInt("ID pesanan: "));
                    System.out.println("Status dimajukan.");
                } else if (choice == 2) {
                    checkout(userId);
                } else {
                    System.out.println("Pilihan tidak tersedia.");
                }
            } catch (AppException | IllegalArgumentException e) {
                System.out.println("Gagal: " + e.getMessage());
            }
        }
    }

    // Menampilkan daftar pesanan
    private void show(List<Order> list) {
        if (list.isEmpty()) {
            System.out.println("Belum ada pesanan.");
            return;
        }
        for (Order order : list) {
            System.out.println(order.getId() + " | " + order.getCara() + " | " + order.getStatus() + " | " + order.getOngkir() + " | " + order.getBayar());
        }
    }

    // Menanyakan pengiriman, alamat, dan pembayaran, lalu membuat pesanan
    private void checkout(long userId) {
        if (!io.confirm("Lanjut checkout?")) {
            System.out.println("Checkout dibatalkan.");
            return;
        }
        for (int i = 0; i < deliveries.size(); i++) {
            System.out.println((i + 1) + ". " + deliveries.get(i).label());
        }
        int nomor = io.readInt("Pilih metode pengiriman: ");
        if (nomor < 1 || nomor > deliveries.size()) {
            System.out.println("Pilihan tidak tersedia.");
            return;
        }
        DeliveryMethod option = deliveries.get(nomor - 1);
        String alamat = io.readLine("Alamat (kosongkan kalau ambil di toko): ");
        for (int i = 0; i < payments.size(); i++) {
            System.out.println((i + 1) + ". " + payments.get(i).label());
        }
        int nomorBayar = io.readInt("Pilih pembayaran: ");
        if (nomorBayar < 1 || nomorBayar > payments.size()) {
            System.out.println("Pilihan tidak tersedia.");
            return;
        }
        orders.checkout(userId, option, payments.get(nomorBayar - 1), alamat);
        System.out.println("Pesanan berhasil dibuat.");
    }
}
