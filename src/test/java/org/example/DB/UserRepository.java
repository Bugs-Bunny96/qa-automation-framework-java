package org.example.DB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

public class UserRepository {

    private static final String TABLE = "app.t_user";

    public Optional<User> findById(UUID id) {
        String sql = "SELECT * FROM " + TABLE + " WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = conn.prepareStatement(sql)) {

            preparedStatement.setObject(1, id);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    User user = mapRow(resultSet);
                    return Optional.of(user);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to load transaction by id", e);
        }

        return Optional.empty();
    }

    private User mapRow(ResultSet resultSet) throws SQLException {
        User user = new User();

        user.setId((UUID) resultSet.getObject("id"));
        user.setBankId((UUID) resultSet.getObject("bank_id"));
        user.setUserName(resultSet.getString("user_name"));
        user.setUserRole(resultSet.getString("user_role"));
        user.setRegion(resultSet.getString("region"));
        user.setPhoneNumber(resultSet.getString("phone_number"));
        user.setEmail(resultSet.getString("email"));
        user.setUserPassword(resultSet.getString("user_password"));
        user.setUserStatus(resultSet.getString("user_status"));
        user.setCreatedAt(resultSet.getObject("created_at", java.time.OffsetDateTime.class));
        user.setUpdatedAt(resultSet.getObject("updated_at", java.time.OffsetDateTime.class));

        return user;
    }

    public Optional<User> findByEmail(String email) {
        String sql = "SELECT * FROM " + TABLE + " WHERE email = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = conn.prepareStatement(sql)) {

            preparedStatement.setString(1, email);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    User user = mapRow(resultSet);
                    return Optional.of(user);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to load user by email", e);
        }

        return Optional.empty();
    }
}