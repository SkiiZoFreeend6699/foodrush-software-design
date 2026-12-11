package comptes;

import catalogue.Restaurant;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * J3 fig. 13 — Panier. Porte les règles de prix RM-01 à RM-06 (traçabilité 8.3).
 * Associations : Panier 1 *--> 1..* LignePanier, * --> 1 Restaurant.
 */
public class Panier {
    // Règles métier du cahier des charges (partie 1.2 du rapport)
    private static final double FRAIS_BASE = 2.0;            // RM-01 : 2 DT jusqu'à 3 km
    private static final double DISTANCE_INCLUSE_KM = 3.0;
    private static final double FRAIS_PAR_KM = 0.5;          // RM-02 : +0,5 DT par km au-delà
    private static final double MAJORATION_POINTE = 1.0;     // RM-03 : +1 DT 12–14 h et 19–21 h
    private static final double SEUIL_ABONNE = 15.0;         // RM-04 : livraison offerte à l'abonné au-delà de 15 DT
    private static final double MINIMUM_COMMANDE = 10.0;     // RM-05 : 10 DT minimum
    private static final double REDUCTION_ETUDIANT = 0.10;   // RM-06 : -10 % du lundi au jeudi

    private LocalDateTime dateCreation;
    private final Restaurant restaurant;
    private final List<LignePanier> lignes = new ArrayList<>();

    // Détail du dernier calcul de calculerTotal(), recopié par «create» Commande(p, a, pa)
    private double montantPlats;
    private double reduction;
    private double distanceKm;
    private double fraisLivraison;

    public Panier(Restaurant restaurant) {
        this.restaurant = restaurant;
        this.dateCreation = LocalDateTime.now();
    }

    /** + verifierDisponibilite() : boolean — restaurant ouvert, plats disponibles, minimum 10 DT (EF-06, RM-05). */
    public boolean verifierDisponibilite() {
        if (!restaurant.estOuvert()) {
            return false;
        }
        for (LignePanier lp : lignes) {
            if (!lp.estDisponible()) {
                return false;
            }
        }
        return calculerMontantPlats() >= MINIMUM_COMMANDE;
    }

    /** + calculerTotal(distance : double, cl : Client) : double — J3 fig. 06. */
    public double calculerTotal(double distance, Client cl) {
        montantPlats = calculerMontantPlats();

        boolean etudiant = cl.estEtudiantJustifie();
        DayOfWeek jour = LocalDateTime.now().getDayOfWeek();
        boolean lundiAuJeudi = jour.getValue() <= DayOfWeek.THURSDAY.getValue();
        reduction = (etudiant && lundiAuJeudi) ? montantPlats * REDUCTION_ETUDIANT : 0.0;

        distanceKm = distance;
        fraisLivraison = calculerFraisLivraison(distance, cl);

        return montantPlats - reduction + fraisLivraison;
    }

    /** - calculerMontantPlats() : double — somme des sous-totaux des lignes. */
    private double calculerMontantPlats() {
        double somme = 0.0;
        for (LignePanier lp : lignes) {
            somme += lp.calculerSousTotal();
        }
        return somme;
    }

    /** - calculerFraisLivraison(distance : double, cl : Client) : double — RM-01 à RM-04. */
    private double calculerFraisLivraison(double distance, Client cl) {
        if (cl.estAbonne() && montantPlats > SEUIL_ABONNE) {
            return 0.0;                                                  // RM-04
        }
        double frais = FRAIS_BASE;                                       // RM-01
        if (distance > DISTANCE_INCLUSE_KM) {
            frais += (distance - DISTANCE_INCLUSE_KM) * FRAIS_PAR_KM;    // RM-02
        }
        int h = LocalDateTime.now().getHour();
        if ((h >= 12 && h < 14) || (h >= 19 && h < 21)) {
            frais += MAJORATION_POINTE;                                  // RM-03
        }
        return frais;
    }

    /** + getLignes() : LignePanier [*] */
    public List<LignePanier> getLignes() {
        return lignes;
    }

    /** + vider() : void */
    public void vider() {
        lignes.clear();
    }

    // --- accesseurs nécessaires à «create» Commande(p, a, pa) ---
    public Restaurant getRestaurant() {
        return restaurant;
    }

    public double getMontantPlats() {
        return montantPlats;
    }

    public double getReduction() {
        return reduction;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public double getFraisLivraison() {
        return fraisLivraison;
    }

    // --- mise en place des données de démonstration (cas « Composer son panier » hors prototype) ---
    public void ajouterLigne(LignePanier lp) {
        lignes.add(lp);
    }
}
