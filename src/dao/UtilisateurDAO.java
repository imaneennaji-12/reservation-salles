package dao;
import model.Utilisateur;
import java.sql.*;

public class UtilisateurDAO {
    public Utilisateur authentifier(String email, String mdp) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT * FROM utilisateur WHERE email = ? AND motDePasse = ?")) {
            ps.setString(1, email);
            ps.setString(2, mdp);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return new Utilisateur(rs.getInt("id"), rs.getString("nom"),
                        rs.getString("email"), "", rs.getString("role")); // on ne renvoie pas le mot de passe
            return null;
        }
    }
}