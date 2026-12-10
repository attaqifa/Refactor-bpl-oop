package id.ac.polinema.sortik.catalog.repository;

import id.ac.polinema.sortik.catalog.entity.BankAccount;
import id.ac.polinema.sortik.catalog.entity.Store;
import id.ac.polinema.sortik.core.AppException;
import id.ac.polinema.sortik.core.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcStoreRepository implements StoreRepository {
    @Override
    public Optional<Store> find() {
        String sql = "SELECT id, nama, alamat, jam, wa, ongkir, logo, qris FROM toko WHERE id = 1";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet row = statement.executeQuery()) {
            if (!row.next()) {
                return Optional.empty();
            }
            List<BankAccount> accounts = new ArrayList<>();
            try (PreparedStatement accountQuery = connection.prepareStatement(
                    "SELECT bank, nomor, atas_nama FROM rekening ORDER BY id");
                 ResultSet accountRows = accountQuery.executeQuery()) {
                while (accountRows.next()) {
                    accounts.add(new BankAccount(accountRows.getString("bank"),
                            accountRows.getString("nomor"), accountRows.getString("atas_nama")));
                }
            }
            return Optional.of(Store.fromRow(row, accounts));
        } catch (SQLException e) {
            throw databaseError(e);
        }
    }

    @Override
    public void update(Store store) {
        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                String sql = "UPDATE toko SET nama = ?, alamat = ?, jam = ?, wa = ?, ongkir = ?, "
                        + "logo = ?, qris = ? WHERE id = 1";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, store.getNama());
                    statement.setString(2, store.getAlamat());
                    statement.setString(3, store.getJam());
                    statement.setString(4, store.getWa());
                    statement.setInt(5, store.getOngkir());
                    setNullableString(statement, 6, store.getLogo() == null ? null : store.getLogo().nilaiSimpanan());
                    setNullableString(statement, 7, store.getQris() == null ? null : store.getQris().nilaiSimpanan());
                    if (statement.executeUpdate() == 0) {
                        throw new AppException("Data toko belum diisi.");
                    }
                }
                try (PreparedStatement delete = connection.prepareStatement("DELETE FROM rekening")) {
                    delete.executeUpdate();
                }
                String accountSql = "INSERT INTO rekening (bank, nomor, atas_nama) VALUES (?, ?, ?)";
                try (PreparedStatement insert = connection.prepareStatement(accountSql)) {
                    for (BankAccount account : store.getRekening()) {
                        insert.setString(1, account.getBank());
                        insert.setString(2, account.getNomor());
                        insert.setString(3, account.getAtasNama());
                        insert.addBatch();
                    }
                    insert.executeBatch();
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        } catch (SQLException e) {
            throw databaseError(e);
        }
    }

    private void setNullableString(PreparedStatement statement, int index, String value) throws SQLException {
        if (value == null) {
            statement.setNull(index, java.sql.Types.VARCHAR);
        } else {
            statement.setString(index, value);
        }
    }

    private void rollback(Connection connection, Exception cause) {
        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            cause.addSuppressed(rollbackError);
        }
    }

    private AppException databaseError(SQLException e) {
        return new AppException("Kesalahan database pada data toko.", e);
    }
}
