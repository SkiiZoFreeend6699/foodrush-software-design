package comptes;

/**
 * J3 fig. 13 — Livreur.
 * Présent uniquement parce que Commande.getLivreur() le renvoie : le cas
 * « Effectuer une livraison » (qui affecte un livreur) est hors du prototype.
 */
public class Livreur extends Utilisateur {
    public Livreur(String nom, String email, String telephone, String motDePasse) {
        super(nom, email, telephone, motDePasse);
    }
}
