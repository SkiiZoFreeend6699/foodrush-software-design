package comptes;

/** J3 fig. 13 — Utilisateur {abstract}. */
public abstract class Utilisateur {
    protected String nom;
    protected String email;
    protected String telephone;
    protected String motDePasse;

    protected Utilisateur(String nom, String email, String telephone, String motDePasse) {
        this.nom = nom;
        this.email = email;
        this.telephone = telephone;
        this.motDePasse = motDePasse;
    }

    public String getNom() {
        return nom;
    }
}
