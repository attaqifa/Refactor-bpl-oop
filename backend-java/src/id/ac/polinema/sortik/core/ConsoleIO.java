package id.ac.polinema.sortik.core;

import java.util.Scanner;

// Membaca ketikan pengguna di terminal
public class ConsoleIO {
    private final Scanner scanner = new Scanner(System.in);

    // Membaca teks
    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    // Membaca angka, ditanya lagi kalau yang diketik bukan angka
    public int readInt(String prompt) {
        while (true) {
            String text = readLine(prompt);
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Masukkan angka yang valid.");
            }
        }
    }
    // Menanyakan ya atau tidak, hasilnya true kalau pengguna mengetik y
    public boolean confirm(String prompt) {
        String answer = readLine(prompt + " (y/n) ");
        return answer.equalsIgnoreCase("y");
    }
}
