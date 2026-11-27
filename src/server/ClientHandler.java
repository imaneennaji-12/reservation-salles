package server;

import dao.*;
import model.*;
import java.io.*;
import java.net.Socket;
import java.sql.SQLException;
import util.FileManager;

public class ClientHandler implements Runnable {
    private static final Object LOCK = new Object();   // partagé par tous les clients
    private final Socket socket;
    private String utilisateur = "anonyme";
    private String role = "";
    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final SalleDAO salleDAO = new SalleDAO();
    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    public ClientHandler(Socket socket) { this.socket = socket; }

    @Override
    public void run() {
        try (ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream())) {
            out.flush();   // important : out avant in, des deux côtés, sinon blocage
            try (ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {
                while (true) {
                    Request req = (Request) in.readObject();
                    Response rep = traiter(req);
FileManager.log(utilisateur, req.getAction(),
        (rep.isSucces() ? "SUCCES" : "ECHEC") + " - " + rep.getMessage());
                    out.reset();
                    out.writeObject(rep);
                    out.flush();
                }
            }
        } catch (EOFException | java.net.SocketException e) {
            System.out.println("Client déconnecté : " + socket.getInetAddress());
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    private Response traiter(Request req) {
        try {
            if (req.getAction().endsWith("_SALLE") && !"ADMIN".equals(role))
    return Response.ko("Action réservée à l'administrateur");
            switch (req.getAction()) {
                case "LOGIN": {
    String[] id = (String[]) req.getData();
    Utilisateur u = utilisateurDAO.authentifier(id[0], id[1]);
    
    if (u != null) {
        utilisateur = u.getEmail();
        role = u.getRole();      // à partir de là, les logs portent son email
        return Response.ok("Bienvenue " + u.getNom(), u);
    }
    return Response.ko("Email ou mot de passe incorrect");
}
                case "LISTE_SALLES":
                    return Response.ok("OK", (Serializable) salleDAO.lireTout());
                case "LISTE_RESERVATIONS":
                    return Response.ok("OK", (Serializable) reservationDAO.lireTout());
                case "AJOUTER_RESERVATION": {
                    synchronized (LOCK) {
                        boolean ok = reservationDAO.ajouter((Reservation) req.getData());
                        return ok ? Response.ok("Réservation ajoutée", null)
                                  : Response.ko("Salle indisponible sur ce créneau");
                    }
                }
                case "MODIFIER_RESERVATION": {
                    synchronized (LOCK) {
                        boolean ok = reservationDAO.modifier((Reservation) req.getData());
                        return ok ? Response.ok("Réservation modifiée", null)
                                  : Response.ko("Salle indisponible sur ce créneau");
                    }
                }
                case "ANNULER_RESERVATION":
                    return reservationDAO.annuler((Integer) req.getData())
                            ? Response.ok("Réservation annulée", null) : Response.ko("Réservation introuvable");
                case "SUPPRIMER_RESERVATION":
                    return reservationDAO.supprimer((Integer) req.getData())
                            ? Response.ok("Réservation supprimée", null) : Response.ko("Réservation introuvable");
                case "AJOUTER_SALLE":
                    salleDAO.ajouter((Salle) req.getData());
                    return Response.ok("Salle ajoutée", null);
                case "MODIFIER_SALLE":
                    return salleDAO.modifier((Salle) req.getData())
                            ? Response.ok("Salle modifiée", null) : Response.ko("Salle introuvable");
                case "SUPPRIMER_SALLE":
                    return salleDAO.supprimer((Integer) req.getData())
                            ? Response.ok("Salle supprimée", null) : Response.ko("Salle introuvable");
                default:
                    return Response.ko("Action inconnue : " + req.getAction());
            }
        } catch (SQLException e) {
            return Response.ko("Erreur base de données : " + e.getMessage());
        }
    }
}