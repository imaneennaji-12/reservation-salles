package gui;

import client.ReservationClient;
import model.*;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class DashboardPanel extends JPanel {
    private final ReservationClient client;
    private final JLabel lblSalles = new JLabel("-");
    private final JLabel lblDispo = new JLabel("-");
    private final JLabel lblReservations = new JLabel("-");
    private final JLabel lblConfirmees = new JLabel("-");
    private final JLabel lblAnnulees = new JLabel("-");

    public DashboardPanel(ReservationClient client) {
        this.client = client;
        setLayout(new BorderLayout());

        JPanel grille = new JPanel(new GridLayout(0, 2, 15, 15));
        grille.setBorder(BorderFactory.createEmptyBorder(30, 80, 30, 80));
        Font f = new Font("SansSerif", Font.BOLD, 18);
        ajouter(grille, "Nombre de salles", lblSalles, f);
        ajouter(grille, "Salles disponibles", lblDispo, f);
        ajouter(grille, "Réservations (total)", lblReservations, f);
        ajouter(grille, "Réservations confirmées", lblConfirmees, f);
        ajouter(grille, "Réservations annulées", lblAnnulees, f);

        JButton btnActualiser = new JButton("Actualiser");
        btnActualiser.addActionListener(e -> actualiser());

        add(grille, BorderLayout.CENTER);
        add(btnActualiser, BorderLayout.SOUTH);
        actualiser();
    }

    private void ajouter(JPanel p, String titre, JLabel valeur, Font f) {
        JLabel t = new JLabel(titre + " :");
        t.setFont(f); valeur.setFont(f);
        p.add(t); p.add(valeur);
    }

    @SuppressWarnings("unchecked")
    public void actualiser() {
        Worker.run(() -> {
            List<Salle> salles = (List<Salle>) client.envoyer(new Request("LISTE_SALLES", null)).getData();
            List<Reservation> res = (List<Reservation>) client.envoyer(new Request("LISTE_RESERVATIONS", null)).getData();
            long dispo = salles.stream().filter(Salle::isDisponible).count();
            long conf = res.stream().filter(r -> "CONFIRMEE".equals(r.getStatut())).count();
            long annul = res.stream().filter(r -> "ANNULEE".equals(r.getStatut())).count();
            return new long[]{salles.size(), dispo, res.size(), conf, annul};
        }, s -> {
            lblSalles.setText(String.valueOf(s[0]));
            lblDispo.setText(String.valueOf(s[1]));
            lblReservations.setText(String.valueOf(s[2]));
            lblConfirmees.setText(String.valueOf(s[3]));
            lblAnnulees.setText(String.valueOf(s[4]));
        }, e -> Worker.erreurReseau(this, e));
    }
}