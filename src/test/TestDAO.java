package test;

import dao.ReservationDAO;
import model.Reservation;
import java.time.*;

public class TestDAO {
    public static void main(String[] args) throws Exception {
        ReservationDAO dao = new ReservationDAO();

        Reservation r1 = new Reservation(0, 2, 1, LocalDate.of(2026, 12, 1),
                LocalTime.of(10, 0), LocalTime.of(12, 0), "Réunion", null);
        System.out.println("r1 ajoutée ? " + dao.ajouter(r1));      // true

        Reservation r2 = new Reservation(0, 3, 1, LocalDate.of(2026, 12, 1),
                LocalTime.of(11, 0), LocalTime.of(13, 0), "Cours", null);
        System.out.println("r2 ajoutée ? " + dao.ajouter(r2));      // false (chevauchement)

        dao.lireTout().forEach(System.out::println);
    }
}