package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL =
        "jdbc:mysql://localhost:3306/ReservationDB?useSSL=false&serverTimezone=UTC";
    private static final String USER = "projetds";
    private static final String PASSWORD = "";

    // Une nouvelle connexion par appel : plus sûr quand plusieurs threads (clients) l'utiliseront
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}