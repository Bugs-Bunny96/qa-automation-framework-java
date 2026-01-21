package org.example.DB;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static org.example.config.ConfigManager.getInstance;

public class DatabaseConnection {

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(getInstance().dbUrl(), getInstance().dbUser(), getInstance().dbPass());
    }
}