package id.ac.polinema.sortik.order.repository;
import id.ac.polinema.sortik.core.AppException;
import id.ac.polinema.sortik.core.Database;
import id.ac.polinema.sortik.order.entity.CartItem;
import id.ac.polinema.sortik.order.entity.Order;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

    public class JdbcOrderRepository implements OrderRepository {
        @Override
        public List<Order> findByUser (long userId) {
            String sql = "SELECT * FROM pesanan WHERE pembeli_id = ? ORDER BY id DESC";
            try (Connection connection = Database.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, userId);
                try (ResultSet rows = statement.executeQuery()) {
                    List<Order> orders = new ArrayList<>();
                    while (rows.next()) {
                        orders.add(Order.fromRow(rows));
                    }
                    return orders;
                }
                
            } catch (SQLException e) {
                throw databaseError(e);
            }
        }
        private AppException databaseError(SQLException e) {
        return new AppException("Kesalahan database pada pesanan.", e);
    }
}