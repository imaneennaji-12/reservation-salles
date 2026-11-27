package dao;

import model.Reservation;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {

    private Reservation mapper(ResultSet rs) throws SQLException {
        return new Reservation(
            rs.getInt("id"), rs.getInt("idUtilisateur"), rs.getInt("idSalle"),
            rs.getDate("date").toLocalDate(),
            rs.getTime("heureDebut").toLocalTime(),
            rs.getTime("heureFin").toLocalTime(),
            rs.getString("motif"), rs.getString("statut"));
    }

    // CREATE : renvoie false si la salle est déjà prise sur ce créneau
    public boolean ajouter(Reservation r) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                // on verrouille la ligne de la salle : un seul client à la fois passe ici
                PreparedStatement lock = c.prepareStatement(
                    "SELECT id FROM salle WHERE id = ? FOR UPDATE");
                lock.setInt(1, r.getIdSalle());
                lock.executeQuery();

                // chevauchement : début existant < fin demandée ET fin existante > début demandé
                PreparedStatement check = c.prepareStatement(
                    "SELECT COUNT(*) FROM reservation WHERE idSalle = ? AND date = ? " +
                    "AND statut <> 'ANNULEE' AND heureDebut < ? AND heureFin > ?");
                check.setInt(1, r.getIdSalle());
                check.setDate(2, Date.valueOf(r.getDate()));
                check.setTime(3, Time.valueOf(r.getHeureFin()));
                check.setTime(4, Time.valueOf(r.getHeureDebut()));
                ResultSet rs = check.executeQuery();
                rs.next();
                if (rs.getInt(1) > 0) {
                    c.rollback();
                    return false;                       // indisponible
                }

                PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO reservation (idUtilisateur, idSalle, date, heureDebut, heureFin, motif, statut) " +
                    "VALUES (?,?,?,?,?,?,'CONFIRMEE')", Statement.RETURN_GENERATED_KEYS);
                ps.setInt(1, r.getIdUtilisateur());
                ps.setInt(2, r.getIdSalle());
                ps.setDate(3, Date.valueOf(r.getDate()));
                ps.setTime(4, Time.valueOf(r.getHeureDebut()));
                ps.setTime(5, Time.valueOf(r.getHeureFin()));
                ps.setString(6, r.getMotif());
                ps.executeUpdate();
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) r.setId(keys.getInt(1));

                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // READ : toutes les réservations
    public List<Reservation> lireTout() throws SQLException {
        List<Reservation> liste = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM reservation ORDER BY date, heureDebut")) {
            while (rs.next()) liste.add(mapper(rs));
        }
        return liste;
    }

    // READ : une réservation par id
    public Reservation trouverParId(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM reservation WHERE id = ?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapper(rs) : null;
        }
    }

    // UPDATE (motif + horaires) – même vérification de chevauchement, en excluant elle-même
    public boolean modifier(Reservation r) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                PreparedStatement lock = c.prepareStatement(
                    "SELECT id FROM salle WHERE id = ? FOR UPDATE");
                lock.setInt(1, r.getIdSalle());
                lock.executeQuery();

                PreparedStatement check = c.prepareStatement(
                    "SELECT COUNT(*) FROM reservation WHERE idSalle = ? AND date = ? AND id <> ? " +
                    "AND statut <> 'ANNULEE' AND heureDebut < ? AND heureFin > ?");
                check.setInt(1, r.getIdSalle());
                check.setDate(2, Date.valueOf(r.getDate()));
                check.setInt(3, r.getId());
                check.setTime(4, Time.valueOf(r.getHeureFin()));
                check.setTime(5, Time.valueOf(r.getHeureDebut()));
                ResultSet rs = check.executeQuery();
                rs.next();
                if (rs.getInt(1) > 0) { c.rollback(); return false; }

                PreparedStatement ps = c.prepareStatement(
                    "UPDATE reservation SET idSalle=?, date=?, heureDebut=?, heureFin=?, motif=? WHERE id=?");
                ps.setInt(1, r.getIdSalle());
                ps.setDate(2, Date.valueOf(r.getDate()));
                ps.setTime(3, Time.valueOf(r.getHeureDebut()));
                ps.setTime(4, Time.valueOf(r.getHeureFin()));
                ps.setString(5, r.getMotif());
                ps.setInt(6, r.getId());
                ps.executeUpdate();
                c.commit();
                return true;
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }

    // Annulation (le sujet parle d'"annulation") : on change le statut
    public boolean annuler(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "UPDATE reservation SET statut = 'ANNULEE' WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // DELETE (suppression définitive)
    public boolean supprimer(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM reservation WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}