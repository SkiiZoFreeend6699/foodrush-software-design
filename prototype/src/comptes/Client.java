package comptes;

import commun.Adresse;

import java.util.ArrayList;
import java.util.List;

/**
 * J3 fig. 13 — Client.
 * Associations : Client 1 --> 0..1 Panier, 1 --> * Adresse, 1 --> * Abonnement.
 */
public class Client extends Utilisateur {
    private boolean estEtudiant;
    private int pointsFidelite;
    private int nbRefusLivraison;

    private Panier panier;
    private final List<Adresse> adresses = new ArrayList<>();
    private final List<Abonnement> abonnements = new ArrayList<>();

    public Client(String nom, String email, String telephone, String motDePasse, boolean estEtudiant) {
        super(nom, email, telephone, motDePasse);
        this.estEtudiant = estEtudiant;
    }

    /** + getPanier() : Panier */
    public Panier getPanier() {
        return panier;
    }

    /** + estEtudiantJustifie() : boolean (RM-06) */
    public boolean estEtudiantJustifie() {
        return estEtudiant;
    }

    /** + estAbonne() : boolean — /estAbonne de l'analyse (RM-04). */
    public boolean estAbonne() {
        for (Abonnement a : abonnements) {
            if (a.estEnCours()) {
                return true;
            }
        }
        return false;
    }

    /**
     * + crediterPoints(montant : double) : void (EF-31).
     * HYPOTHÈSE : le cahier des charges ne fixe pas le taux ; on crédite 1 point par DT entier.
     */
    public void crediterPoints(double montant) {
        pointsFidelite += (int) montant;
    }

    /** + aRefuseLivraison() : boolean (RM-12) */
    public boolean aRefuseLivraison() {
        return nbRefusLivraison > 0;
    }

    /** + enregistrerRefusLivraison() : void (RM-12) */
    public void enregistrerRefusLivraison() {
        nbRefusLivraison++;
    }

    // --- mise en place des données de démonstration ---
    public void setPanier(Panier panier) {
        this.panier = panier;
    }

    public void enregistrerAdresse(Adresse a) {
        adresses.add(a);
    }

    public void souscrire(Abonnement a) {
        abonnements.add(a);
    }

    public int getPointsFidelite() {
        return pointsFidelite;
    }
}
