package catalogue;

/** J3 fig. 14 — Plat. */
public class Plat {
    private String nom;
    private String description;
    private double prix;
    private boolean enRupture;

    public Plat(String nom, String description, double prix) {
        this.nom = nom;
        this.description = description;
        this.prix = prix;
        this.enRupture = false;
    }

    /** + estDisponible() : boolean */
    public boolean estDisponible() {
        return !enRupture;
    }

    /** + getPrix() : double */
    public double getPrix() {
        return prix;
    }

    /** + mettreEnRupture(r : boolean) : void */
    public void mettreEnRupture(boolean r) {
        this.enRupture = r;
    }

    public String getNom() {
        return nom;
    }
}
