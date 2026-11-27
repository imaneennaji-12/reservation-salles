package test;

import client.ReservationClient;
import model.*;
import util.FileManager;
import java.util.List;

public class TestFichiers {
    @SuppressWarnings("unchecked")
    public static void main(String[] args) throws Exception {
        ReservationClient client = new ReservationClient();
        client.connecter("localhost", 5000);
        client.envoyer(new Request("LOGIN", new String[]{"imane@ensa.ma", "1234"}));

        Response r = client.envoyer(new Request("LISTE_RESERVATIONS", null));
        List<Reservation> liste = (List<Reservation>) r.getData();

        FileManager.exporterCSV(liste, "reservations.csv");
        FileManager.sauvegarder(liste, "reservations.dat");
        System.out.println("Fichiers créés. Relecture du .dat :");
        FileManager.charger("reservations.dat").forEach(System.out::println);

        client.fermer();
    }
}