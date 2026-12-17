package id.ac.polinema.sortik.report.repository;

import id.ac.polinema.sortik.core.AppException;
import id.ac.polinema.sortik.core.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class JdbcFinanceRepository implements FinanceRepository {

    @Override
    public long totalPendapatan() {
        String sql = "SELECT "
                + "COALESCE((SELECT SUM(pi.jumlah * pi.harga_satuan) "
                + "FROM pesanan_item pi "
                + "JOIN pesanan p ON p.id = pi.pesanan_id "
                + "WHERE p.lunas = true AND p.status <> 'Dibatalkan'), 0) + "
                + "COALESCE((SELECT SUM(p.ongkir) "
                + "FROM pesanan p "
                + "WHERE p.lunas = true AND p.status <> 'Dibatalkan'), 0) AS total";
        return queryLong(sql, "Gagal menghitung pendapatan.");
    }

    @Override
    public long totalPengeluaran() {
        String sql = "SELECT COALESCE(SUM(jumlah), 0) AS total FROM pengeluaran";
        return queryLong(sql, "Gagal menghitung pengeluaran.");
    }

    private long queryLong(String sql, String errorMessage) {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            if (result.next()) {
                return result.getLong("total");
            }
            return 0L;
        } catch (SQLException e) {
            throw new AppException(errorMessage, e);
        }
    }
}
