package gui;

import client.ReservationClient;
import model.*;
import util.FileManager;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class ReservationsPanel extends JPanel {
    private final ReservationClient client;
    private final Utilisateur user;
    private List<Reservation> donnees = new ArrayList<>();

    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"ID", "Utilisateur", "Salle", "Date", "Début", "Fin", "Motif", "Statut"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(modele);
    private final TableRowSorter<DefaultTableModel> tri = new TableRowSorter<>(modele);
    private final JTextField recherche = new JTextField(25);

    public ReservationsPanel(ReservationClient client, Utilisateur user) {
        this.client = client;
        this.user = user;
        setLayout(new BorderLayout(5, 5));
        table.setRowSorter(tri);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // --- Recherche (en direct) ---
        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        haut.add(new JLabel("Recherche :"));
        haut.add(recherche);
        recherche.getDocument().addDocumentListener(new DocumentListener() {
            void filtrer() {
                String t = recherche.getText().trim();
                tri.setRowFilter(t.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(t)));
            }
            public void insertUpdate(DocumentEvent e) { filtrer(); }
            public void removeUpdate(DocumentEvent e) { filtrer(); }
            public void changedUpdate(DocumentEvent e) { filtrer(); }
        });

        // --- Boutons ---
        JPanel bas = new JPanel(new GridLayout(0, 4, 5, 5));
        bas.add(bouton("Ajouter", e -> ajouter()));
        bas.add(bouton("Modifier", e -> modifier()));
        bas.add(bouton("Annuler la réservation", e -> annuler()));
        bas.add(bouton("Supprimer", e -> supprimer()));
        bas.add(bouton("Actualiser", e -> charger()));
        bas.add(bouton("Exporter CSV", e -> exporterCSV()));
        bas.add(bouton("Sauvegarder (.dat)", e -> sauvegarder()));
        bas.add(bouton("Lire une sauvegarde", e -> lireSauvegarde()));

        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);
        charger();
    }

    private JButton bouton(String titre, java.awt.event.ActionListener l) {
        JButton b = new JButton(titre);
        b.addActionListener(l);
        return b;
    }

    // ---------- Chargement / affichage ----------
    @SuppressWarnings("unchecked")
    private void charger() {
        Worker.run(() -> (List<Reservation>) client.envoyer(new Request("LISTE_RESERVATIONS", null)).getData(),
                liste -> afficher(liste),
                e -> Worker.erreurReseau(this, e));
    }

    private void afficher(List<Reservation> liste) {
        donnees = liste;
        modele.setRowCount(0);
        for (Reservation r : liste)
            modele.addRow(new Object[]{r.getId(), r.getIdUtilisateur(), r.getIdSalle(), r.getDate(),
                    r.getHeureDebut(), r.getHeureFin(), r.getMotif(), r.getStatut()});
    }

    private Reservation selection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionne d'abord une ligne du tableau.");
            return null;
        }
        Reservation r = donnees.get(table.convertRowIndexToModel(row));
        if (!"ADMIN".equals(user.getRole()) && r.getIdUtilisateur() != user.getId()) {
            JOptionPane.showMessageDialog(this, "Tu ne peux agir que sur tes propres réservations.");
            return null;
        }
        return r;
    }

    // ---------- Actions ----------
    @SuppressWarnings("unchecked")
    private void ajouter() {
        Worker.run(() -> (List<Salle>) client.envoyer(new Request("LISTE_SALLES", null)).getData(),
                salles -> {
                    Reservation r = saisir(salles, null);
                    if (r != null) envoyerEtRecharger("AJOUTER_RESERVATION", r);
                }, e -> Worker.erreurReseau(this, e));
    }

    @SuppressWarnings("unchecked")
    private void modifier() {
        Reservation sel = selection();
        if (sel == null) return;
        Worker.run(() -> (List<Salle>) client.envoyer(new Request("LISTE_SALLES", null)).getData(),
                salles -> {
                    Reservation r = saisir(salles, sel);
                    if (r != null) envoyerEtRecharger("MODIFIER_RESERVATION", r);
                }, e -> Worker.erreurReseau(this, e));
    }

    private void annuler() {
        Reservation sel = selection();
        if (sel != null && confirmer("Annuler la réservation " + sel.getId() + " ?"))
            envoyerEtRecharger("ANNULER_RESERVATION", sel.getId());
    }

    private void supprimer() {
        Reservation sel = selection();
        if (sel != null && confirmer("Supprimer définitivement la réservation " + sel.getId() + " ?"))
            envoyerEtRecharger("SUPPRIMER_RESERVATION", sel.getId());
    }

    private boolean confirmer(String msg) {
        return JOptionPane.showConfirmDialog(this, msg, "Confirmation", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    private void envoyerEtRecharger(String action, java.io.Serializable data) {
        Worker.run(() -> client.envoyer(new Request(action, data)), rep -> {
            JOptionPane.showMessageDialog(this, rep.getMessage(), rep.isSucces() ? "Succès" : "Échec",
                    rep.isSucces() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
            charger();
        }, e -> Worker.erreurReseau(this, e));
    }

    // ---------- Fichiers ----------
    private void exporterCSV() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File("reservations.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        String chemin = fc.getSelectedFile().getPath();
        Worker.run(() -> { FileManager.exporterCSV(donnees, chemin); return chemin; },
                p -> JOptionPane.showMessageDialog(this, "Export réalisé : " + p),
                e -> JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage()));
    }

    private void sauvegarder() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File("reservations.dat"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        String chemin = fc.getSelectedFile().getPath();
        Worker.run(() -> { FileManager.sauvegarder(donnees, chemin); return chemin; },
                p -> JOptionPane.showMessageDialog(this, "Sauvegarde réalisée : " + p),
                e -> JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage()));
    }

    private void lireSauvegarde() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File("reservations.dat"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        String chemin = fc.getSelectedFile().getPath();
        Worker.run(() -> FileManager.charger(chemin), liste -> {
            afficher(liste);
            JOptionPane.showMessageDialog(this, liste.size() + " réservation(s) lue(s) dans le fichier.\n"
                    + "Clique sur « Actualiser » pour revenir aux données du serveur.");
        }, e -> JOptionPane.showMessageDialog(this, "Lecture impossible : " + e.getMessage()));
    }

    // ---------- Formulaire ajout / modification ----------
    private Reservation saisir(List<Salle> salles, Reservation ex) {
        if (salles.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Aucune salle disponible.");
            return null;
        }
        JComboBox<Salle> cbSalle = new JComboBox<>(salles.toArray(new Salle[0]));
        JTextField tfDate = new JTextField(ex == null ? LocalDate.now().plusDays(1).toString() : ex.getDate().toString());
        JTextField tfDebut = new JTextField(ex == null ? "10:00" : ex.getHeureDebut().toString());
        JTextField tfFin = new JTextField(ex == null ? "12:00" : ex.getHeureFin().toString());
        JTextField tfMotif = new JTextField(ex == null ? "" : ex.getMotif());
        if (ex != null)
            for (int i = 0; i < cbSalle.getItemCount(); i++)
                if (cbSalle.getItemAt(i).getId() == ex.getIdSalle()) cbSalle.setSelectedIndex(i);

        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("Salle :"));                   p.add(cbSalle);
        p.add(new JLabel("Date (aaaa-mm-jj) :"));       p.add(tfDate);
        p.add(new JLabel("Heure début (hh:mm) :"));     p.add(tfDebut);
        p.add(new JLabel("Heure fin (hh:mm) :"));       p.add(tfFin);
        p.add(new JLabel("Motif :"));                   p.add(tfMotif);

        while (true) {
            int rep = JOptionPane.showConfirmDialog(this, p,
                    ex == null ? "Nouvelle réservation" : "Modifier la réservation " + ex.getId(),
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (rep != JOptionPane.OK_OPTION) return null;
            try {
                LocalDate d = LocalDate.parse(tfDate.getText().trim());
                LocalTime h1 = LocalTime.parse(tfDebut.getText().trim());
                LocalTime h2 = LocalTime.parse(tfFin.getText().trim());
                if (!h2.isAfter(h1)) {
                    JOptionPane.showMessageDialog(this, "L'heure de fin doit être après l'heure de début.");
                    continue;
                }
                Salle s = (Salle) cbSalle.getSelectedItem();
                return new Reservation(ex == null ? 0 : ex.getId(),
                        ex == null ? user.getId() : ex.getIdUtilisateur(),
                        s.getId(), d, h1, h2, tfMotif.getText().trim(),
                        ex == null ? null : ex.getStatut());
            } catch (DateTimeParseException e) {
                JOptionPane.showMessageDialog(this, "Format invalide. Exemple : date 2026-12-05, heure 14:30");
            }
        }
    }
}