package gui;

import client.ReservationClient;
import model.Request;
import model.Utilisateur;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final JTextField emailField = new JTextField("imane@ensa.ma", 20);
    private final JPasswordField mdpField = new JPasswordField("1234", 20);
    private final JButton btnConnexion = new JButton("Connexion");
    private final JLabel statut = new JLabel(" ", SwingConstants.CENTER);

    public LoginFrame() {
        super("Réservation de salles - Authentification");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        form.add(new JLabel("Email :"));        form.add(emailField);
        form.add(new JLabel("Mot de passe :")); form.add(mdpField);

        JPanel bas = new JPanel(new GridLayout(0, 1, 5, 5));
        bas.setBorder(BorderFactory.createEmptyBorder(0, 20, 15, 20));
        bas.add(btnConnexion);
        bas.add(statut);

        add(form, BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(btnConnexion);   // touche Entrée = Connexion

        btnConnexion.addActionListener(e -> connecter());
        pack();
        setLocationRelativeTo(null);
    }

    private void connecter() {
        String email = emailField.getText().trim();
        String mdp = new String(mdpField.getPassword());
        ReservationClient client = new ReservationClient();

        btnConnexion.setEnabled(false);
        statut.setText("Connexion en cours...");

        Worker.run(() -> {
            client.connecter("localhost", 5000);
            return client.envoyer(new Request("LOGIN", new String[]{email, mdp}));
        }, rep -> {
            if (rep.isSucces()) {
                Utilisateur u = (Utilisateur) rep.getData();
                new MainFrame(client, u).setVisible(true);
                dispose();
            } else {
                statut.setText(rep.getMessage());
                btnConnexion.setEnabled(true);
                client.fermer();
            }
        }, err -> {
            statut.setText("Serveur injoignable");
            btnConnexion.setEnabled(true);
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}