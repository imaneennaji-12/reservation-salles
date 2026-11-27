package util;

import model.Reservation;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class FileManager {
    private static final String LOG_FILE = "logs.txt";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // 1) logs.txt : date | utilisateur | opération | résultat
    //    synchronized : plusieurs threads (clients) écrivent dans le même fichier
    public static synchronized void log(String utilisateur, String operation, String resultat) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(LOG_FILE, true))) {   // true = ajouter à la fin
            pw.println(LocalDateTime.now().format(FMT) + " | " + utilisateur + " | " + operation + " | " + resultat);
        } catch (IOException e) {
            System.err.println("Erreur écriture logs : " + e.getMessage());
        }
    }

    // 2) Export CSV (séparateur ; pour qu'Excel l'ouvre bien)
    public static void exporterCSV(List<Reservation> liste, String chemin) throws IOException {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(chemin), StandardCharsets.UTF_8))) {
            pw.write('\uFEFF');   // pour que Excel affiche bien les accents
            pw.println("id;idUtilisateur;idSalle;date;heureDebut;heureFin;motif;statut");
            for (Reservation r : liste) {
                String motif = r.getMotif() == null ? "" : r.getMotif().replace("\"", "\"\"");
                pw.println(r.getId() + ";" + r.getIdUtilisateur() + ";" + r.getIdSalle() + ";"
                        + r.getDate() + ";" + r.getHeureDebut() + ";" + r.getHeureFin() + ";\""
                        + motif + "\";" + r.getStatut());
            }
        }
    }

    // 3) Sauvegarde binaire (sérialisation Java)
    public static void sauvegarder(List<Reservation> liste, String chemin) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(chemin))) {
            oos.writeObject(new ArrayList<>(liste));
        }
    }

    // ... puis lecture
    @SuppressWarnings("unchecked")
    public static List<Reservation> charger(String chemin) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(chemin))) {
            return (List<Reservation>) ois.readObject();
        }
    }
}