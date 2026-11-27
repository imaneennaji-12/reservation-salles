package dao;
import model.Salle;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SalleDAO {
    public List<Salle> lireTout() throws SQLException {
        List<Salle> liste = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM salle ORDER BY id")) {
            while (rs.next())
                liste.add(new Salle(rs.getInt("id"), rs.getString("nom"), rs.getString("type"),
                        rs.getInt("capacite"), rs.getBoolean("disponible")));
        }
        return liste;
    }

    public void ajouter(Salle s) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "INSERT INTO salle (nom, type, capacite, disponible) VALUES (?,?,?,?)")) {
            ps.setString(1, s.getNom()); ps.setString(2, s.getType());
            ps.setInt(3, s.getCapacite()); ps.setBoolean(4, s.isDisponible());
            ps.executeUpdate();
        }
    }

    public boolean modifier(Salle s) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "UPDATE salle SET nom=?, type=?, capacite=?, disponible=? WHERE id=?")) {
            ps.setString(1, s.getNom()); ps.setString(2, s.getType());
            ps.setInt(3, s.getCapacite()); ps.setBoolean(4, s.isDisponible());
            ps.setInt(5, s.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean supprimer(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM salle WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}