package gui;

import client.ReservationClient;
import model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SallesPanel extends JPanel {
    private final ReservationClient client;
    private List<Salle> donnees = new ArrayList<>();

    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"ID", "Nom", "Type", "Capacité", "Disponible"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(modele);

    public SallesPanel(ReservationClient client) {
        this.client = client;
        setLayout(new BorderLayout(5, 5));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);

        JPanel bas = new JPanel(new GridLayout(1, 0, 5, 5));
        bas.add(bouton("Ajouter une salle", e -> ajouter()));
        bas.add(bouton("Modifier", e -> modifier()));
        bas.add(bouton("Supprimer", e -> supprimer()));
        bas.add(bouton("Actualiser", e -> charger()));

        add(new JLabel("  Administration des salles", SwingConstants.LEFT), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);
        charger();
    }

    private JButton bouton(String titre, java.awt.event.ActionListener l) {
        JButton b = new JButton(titre);
        b.addActionListener(l);
        return b;
    }

    @SuppressWarnings("unchecked")
    private void charger() {
        Worker.run(() -> (List<Salle>) client.envoyer(new Request("LISTE_SALLES", null)).getData(),
                liste -> {
                    donnees = liste;
                    modele.setRowCount(0);
                    for (Salle s : liste)
                        modele.addRow(new Object[]{s.getId(), s.getNom(), s.getType(),
                                s.getCapacite(), s.isDisponible() ? "Oui" : "Non"});
                }, e -> Worker.erreurReseau(this, e));
    }

    private Salle selection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionne d'abord une salle.");
            return null;
        }
        return donnees.get(table.convertRowIndexToModel(row));
    }

    private void ajouter() {
        Salle s = saisir(null);
        if (s != null) envoyerEtRecharger("AJOUTER_SALLE", s);
    }

    private void modifier() {
        Salle sel = selection();
        if (sel == null) return;
        Salle s = saisir(sel);
        if (s != null) envoyerEtRecharger("MODIFIER_SALLE", s);
    }

    private void supprimer() {
        Salle sel = selection();
        if (sel == null) return;
        if (JOptionPane.showConfirmDialog(this, "Supprimer la salle « " + sel.getNom() + " » ?",
                "Confirmation", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)
            envoyerEtRecharger("SUPPRIMER_SALLE", sel.getId());
    }

    private void envoyerEtRecharger(String action, java.io.Serializable data) {
        Worker.run(() -> client.envoyer(new Request(action, data)), rep -> {
            String msg = rep.getMessage();
            if (!rep.isSucces() && msg.contains("foreign key"))
                msg = "Impossible : cette salle a des réservations. Mets-la plutôt en « indisponible ».";
            JOptionPane.showMessageDialog(this, msg, rep.isSucces() ? "Succès" : "Échec",
                    rep.isSucces() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
            charger();
        }, e -> Worker.erreurReseau(this, e));
    }

    private Salle saisir(Salle ex) {
        JTextField tfNom = new JTextField(ex == null ? "" : ex.getNom());
        JComboBox<String> cbType = new JComboBox<>(new String[]{"Cours", "TP", "Amphi", "Réunion"});
        JTextField tfCap = new JTextField(ex == null ? "30" : String.valueOf(ex.getCapacite()));
        JCheckBox ckDispo = new JCheckBox("Disponible", ex == null || ex.isDisponible());
        if (ex != null) cbType.setSelectedItem(ex.getType());

        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("Nom :"));      p.add(tfNom);
        p.add(new JLabel("Type :"));     p.add(cbType);
        p.add(new JLabel("Capacité :")); p.add(tfCap);
        p.add(new JLabel(""));           p.add(ckDispo);

        while (true) {
            int rep = JOptionPane.showConfirmDialog(this, p,
                    ex == null ? "Nouvelle salle" : "Modifier la salle " + ex.getId(),
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (rep != JOptionPane.OK_OPTION) return null;
            try {
                String nom = tfNom.getText().trim();
                int cap = Integer.parseInt(tfCap.getText().trim());
                if (nom.isEmpty() || cap <= 0) throw new NumberFormatException();
                return new Salle(ex == null ? 0 : ex.getId(), nom,
                        (String) cbType.getSelectedItem(), cap, ckDispo.isSelected());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Nom obligatoire et capacité = nombre positif.");
            }
        }
    }
}