package gui;

import client.ReservationClient;
import model.Utilisateur;
import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainFrame extends JFrame {
    private final ReservationClient client;
    private final Utilisateur utilisateur;

    public MainFrame(ReservationClient client, Utilisateur utilisateur) {
        super("Réservation de salles - " + utilisateur);
        this.client = client;
        this.utilisateur = utilisateur;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(950, 600);
        setLocationRelativeTo(null);

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Tableau de bord", new DashboardPanel(client));
        onglets.addTab("Réservations", new ReservationsPanel(client, utilisateur));
       if ("ADMIN".equals(utilisateur.getRole()))
    onglets.addTab("Administration des salles", new SallesPanel(client));new SallesPanel(client);
        add(onglets, BorderLayout.CENTER);

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                client.fermer();
                dispose();
                System.exit(0);
            }
        });
    }
}