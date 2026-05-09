package com.penjualan.db;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import javax.swing.JOptionPane;

public class DBConnection {

    private static final String ENV = System.getProperty("app.env", "development");

    public static Connection getConnection() {
        Properties props = loadConfig();
        String url = props.getProperty("db.url", "jdbc:mysql://localhost:3306/db_penjualan");
        String user = props.getProperty("db.user", "root");
        String pw = props.getProperty("db.password", "");

        try {
            return DriverManager.getConnection(url + "?useSSL=false&serverTimezone=Asia/Jakarta", user, pw);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Koneksi database gagal!\nEnvironment: " + ENV + "\n" + e.getMessage(),
                "Error Koneksi", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private static Properties loadConfig() {
        Properties props = new Properties();
        String path = "config/" + ENV + ".properties";
        try (FileInputStream fis = new FileInputStream(path)) {
            props.load(fis);
        } catch (IOException ignored) {
            // fallback to hardcoded development defaults
        }
        return props;
    }

    public static String getEnvironment() { return ENV; }
}
