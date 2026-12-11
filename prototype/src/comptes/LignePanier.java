package comptes;

import catalogue.Plat;

/** J3 fig. 13 — LignePanier (LignePanier * --> 1 Plat : concerne). */
public class LignePanier {
    private int quantite;
    private final Plat plat;

    public LignePanier(Plat plat, int quantite) {
        this.plat = plat;
        this.quantite = quantite;
    }

    /** + estDisponible() : boolean — délègue au plat (J3 fig. 06). */
    public boolean estDisponible() {
        return plat.estDisponible();
    }

    /** + calculerSousTotal() : double */
    public double calculerSousTotal() {
        return quantite * plat.getPrix();
    }

    public int getQuantite() {
        return quantite;
    }

    public Plat getPlat() {
        return plat;
    }
}
