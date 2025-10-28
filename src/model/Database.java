package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Database {
    private static final Logger LOGGER = Logger.getLogger(Database.class.getName());

    // URL database + parameter tambahan (disarankan)
    private static final String url = "jdbc:mysql://localhost:3306/hotel_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root"; // ubah sesuai user MySQL kamu
    private static final String PASS = "";     // isi password MySQL kamu

    public static Connection getConnection() {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(url, USER, PASS);
            System.out.println("✅ Koneksi ke database berhasil!");
        } catch (SQLException e) {
            String msg = "❌ Gagal koneksi: " + e.getMessage() +
                    " (SQLState=" + e.getSQLState() + ", ErrorCode=" + e.getErrorCode() + ")";
            LOGGER.log(Level.SEVERE, msg, e);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "❌ Gagal koneksi (unexpected): " + e.getMessage(), e);
        }
        return conn;
    }
}
