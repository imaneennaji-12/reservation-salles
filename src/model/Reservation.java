package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

public class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id, idUtilisateur, idSalle;
    private LocalDate date;
    private LocalTime heureDebut, heureFin;
    private String motif, statut;

    public Reservation() {}

    public Reservation(int id, int idUtilisateur, int idSalle, LocalDate date,
                       LocalTime heureDebut, LocalTime heureFin, String motif, String statut) {
        this.id = id; this.idUtilisateur = idUtilisateur; this.idSalle = idSalle;
        this.date = date; this.heureDebut = heureDebut; this.heureFin = heureFin;
        this.motif = motif; this.statut = statut;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdUtilisateur() { return idUtilisateur; }
    public void setIdUtilisateur(int v) { this.idUtilisateur = v; }
    public int getIdSalle() { return idSalle; }
    public void setIdSalle(int v) { this.idSalle = v; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate d) { this.date = d; }
    public LocalTime getHeureDebut() { return heureDebut; }
    public void setHeureDebut(LocalTime h) { this.heureDebut = h; }
    public LocalTime getHeureFin() { return heureFin; }
    public void setHeureFin(LocalTime h) { this.heureFin = h; }
    public String getMotif() { return motif; }
    public void setMotif(String m) { this.motif = m; }
    public String getStatut() { return statut; }
    public void setStatut(String s) { this.statut = s; }

    @Override
    public String toString() {
        return id + " | user " + idUtilisateur + " | salle " + idSalle + " | " + date
               + " " + heureDebut + "-" + heureFin + " | " + motif + " | " + statut;
    }
}