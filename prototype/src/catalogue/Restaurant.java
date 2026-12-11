package catalogue;

import commun.Adresse;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * J3 fig. 14 — Restaurant.
 * Associations : Restaurant 1 *--> * Horaire, 1 *--> * Plat, 0..1 --> 1 Adresse.
 */
public class Restaurant {
    private String nom;
    private String typeCuisine;
    private double tauxCommission;

    private final Adresse adresse;
    private final List<Horaire> horaires = new ArrayList<>();
    private final List<Plat> plats = new ArrayList<>();

    public Restaurant(String nom, String typeCuisine, double tauxCommission, Adresse adresse) {
        this.nom = nom;
        this.typeCuisine = typeCuisine;
        this.tauxCommission = tauxCommission;
        this.adresse = adresse;
    }

    /** + estOuvert() : boolean — vrai si un des horaires couvre l'instant présent. */
    public boolean estOuvert() {
        LocalDateTime maintenant = LocalDateTime.now();
        for (Horaire h : horaires) {
            if (h.couvre(maintenant)) {
                return true;
            }
        }
        return false;
    }

    /** + getAdresse() : Adresse */
    public Adresse getAdresse() {
        return adresse;
    }

    // --- composition (mise en place des données de démonstration) ---
    public void ajouterHoraire(Horaire h) {
        horaires.add(h);
    }

    public void ajouterPlat(Plat p) {
        plats.add(p);
    }

    public String getNom() {
        return nom;
    }
}
