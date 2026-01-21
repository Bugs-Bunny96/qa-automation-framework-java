package org.example.DB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

public class TransactionRepository {

    private static final String TABLE = "app.t_transaction";

    public Optional<Transaction> findById(UUID id) {
        String sql = "SELECT * FROM " + TABLE + " WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = conn.prepareStatement(sql)) {

            preparedStatement.setObject(1, id);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    Transaction t = mapRow(resultSet);
                    return Optional.of(t);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to load transaction by id", e);
        }

        return Optional.empty();
    }

    private Transaction mapRow(ResultSet resultSet) throws SQLException {
        Transaction transaction = new Transaction();

        transaction.setId((UUID) resultSet.getObject("id"));

        transaction.setPayeeName(resultSet.getString("payee_name"));
        transaction.setPayeeAccountNumber(resultSet.getString("payee_account_number"));
        transaction.setPayeeRoutingNumber(resultSet.getString("payee_routing_number"));

        transaction.setPayerName(resultSet.getString("payer_name"));
        transaction.setPayerAccountNumber(resultSet.getString("payer_account_number"));
        transaction.setPayerRoutingNumber(resultSet.getString("payer_routing_number"));

        transaction.setTransactionAmount(resultSet.getBigDecimal("transaction_amount"));
        transaction.setTransactionDate(resultSet.getDate("transaction_date").toLocalDate());
        transaction.setTransactionStatus(resultSet.getString("transaction_status"));

        transaction.setCreatedAt(resultSet.getObject("created_at", java.time.OffsetDateTime.class));
        transaction.setUpdatedAt(resultSet.getObject("updated_at", java.time.OffsetDateTime.class));

        return transaction;
    }
}