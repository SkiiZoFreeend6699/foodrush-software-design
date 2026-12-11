package commandes;

import catalogue.Plat;
import comptes.LignePanier;

/** J3 fig. 15 — LigneCommande (LigneCommande * --> 1 Plat : concerne). */
public class LigneCommande {
    private int quantite;
    private double prixUnitaire;
    private final Plat plat;

    /** + «create» LigneCommande(lp : LignePanier) — le prix est figé au moment de la commande. */
    public LigneCommande(LignePanier lp) {
        this.plat = lp.getPlat();
        this.quantite = lp.getQuantite();
        this.prixUnitaire = lp.getPlat().getPrix();
    }

    /** + calculerSousTotal() : double */
    public double calculerSousTotal() {
        return quantite * prixUnitaire;
    }

    @Override
    public String toString() {
        return String.format("%d x %-22s %7.3f DT", quantite, plat.getNom(), calculerSousTotal());
    }
}
