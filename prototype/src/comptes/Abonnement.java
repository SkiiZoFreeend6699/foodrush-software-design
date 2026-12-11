package comptes;

import java.time.LocalDate;

/** J3 fig. 13 — Abonnement mensuel « livraison gratuite ». */
public class Abonnement {
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private double prixMensuel;

    public Abonnement(LocalDate dateDebut, LocalDate dateFin, double prixMensuel) {
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.prixMensuel = prixMensuel;
    }

    /** + estEnCours() : boolean */
    public boolean estEnCours() {
        LocalDate aujourdHui = LocalDate.now();
        return !aujourdHui.isBefore(dateDebut) && !aujourdHui.isAfter(dateFin);
    }
}
