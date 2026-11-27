package test;

import client.ReservationClient;
import model.*;
import java.time.*;

public class TestClient {
    public static void main(String[] args) throws Exception {
        ReservationClient client = new ReservationClient();
        client.connecter("localhost", 5000);

        Response r = client.envoyer(new Request("LOGIN", new String[]{"imane@ensa.ma", "1234"}));
        System.out.println("LOGIN : " + r.getMessage());
        Utilisateur u = (Utilisateur) r.getData();

        r = client.envoyer(new Request("LISTE_SALLES", null));
        ((java.util.List<?>) r.getData()).forEach(System.out::println);

        Reservation res = new Reservation(0, u.getId(), 2, LocalDate.of(2026, 12, 2),
                LocalTime.of(14, 0), LocalTime.of(16, 0), "Soutenance", null);
        System.out.println("1er ajout : " + client.envoyer(new Request("AJOUTER_RESERVATION", res)).getMessage());
        System.out.println("2e ajout  : " + client.envoyer(new Request("AJOUTER_RESERVATION", res)).getMessage());

        client.fermer();
    }
}