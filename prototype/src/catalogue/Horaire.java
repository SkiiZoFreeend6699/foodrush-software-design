package catalogue;

import java.time.LocalDateTime;
import java.time.LocalTime;

/** J3 fig. 14 — Horaire : un créneau d'ouverture d'un restaurant. */
public class Horaire {
    private JourSemaine jour;
    private LocalTime heureOuverture;
    private LocalTime heureFermeture;

    public Horaire(JourSemaine jour, LocalTime heureOuverture, LocalTime heureFermeture) {
        this.jour = jour;
        this.heureOuverture = heureOuverture;
        this.heureFermeture = heureFermeture;
    }

    /** + couvre(dateHeure : Date) : boolean */
    public boolean couvre(LocalDateTime dateHeure) {
        LocalTime h = dateHeure.toLocalTime();
        return JourSemaine.de(dateHeure.getDayOfWeek()) == jour
                && !h.isBefore(heureOuverture)
                && !h.isAfter(heureFermeture);
    }
}
