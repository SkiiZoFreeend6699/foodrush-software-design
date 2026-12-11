package controle;

import commandes.Commande;
import commun.Adresse;
import commun.ModePaiement;
import comptes.Client;
import comptes.Panier;
import paiement.Paiement;

/**
 * J3 fig. 12 — «control» CtrlCommande. Orchestration du cas « Passer une commande »
 * telle que décrite par la séquence détaillée J3 fig. 06.
 */
public class CtrlCommande {
    private static final double PLAFOND_ESPECES = 60.0; // RM-11

    // État de la conversation entre validerPanier() et confirmerCommande()
    private Client cl;
    private Adresse adresse;
    private Panier p;
    private double total;

    /** + validerPanier(cl : Client, a : Adresse) : double */
    public double validerPanier(Client cl, Adresse a) {
        this.cl = cl;
        this.adresse = a;
        p = cl.getPanier();                                     // p := getPanier()
        boolean dispo = p.verifierDisponibilite();              // dispo := verifierDisponibilite()
        if (!dispo) {
            throw new IllegalStateException(
                    "Panier refusé : restaurant fermé, plat en rupture ou montant des plats < 10 DT (RM-05).");
        }
        Adresse ar = p.getRestaurant().getAdresse();            // a := getAdresse()
        double d = calculerDistance(ar, adresse);               // d := calculerDistance(a, adresse)
        total = p.calculerTotal(d, cl);                         // total := calculerTotal(d, cl)
        return total;
    }

    /** + confirmerCommande(mode : ModePaiement) : String — renvoie le numéro de commande. */
    public String confirmerCommande(ModePaiement mode) {
        // Ordre imposé par la séquence (J2 fig. 08, J3 fig. 06) : validerPanier() avant confirmerCommande()
        if (p == null) {
            throw new IllegalStateException("Validez d'abord le panier.");
        }
        if (mode == ModePaiement.ESPECES && !especesAutorisees(cl, total)) {
            throw new IllegalStateException(
                    "Espèces refusées : total > 60 DT (RM-11) ou refus de livraison passé (RM-12).");
        }
        Paiement pa = new Paiement(mode, total);                // «create» Paiement(mode, total)
        boolean accord = pa.payer();                            // accord := payer()
        if (!accord) {
            throw new IllegalStateException("Paiement refusé : aucune commande enregistrée.");
        }
        Commande c = new Commande(p, adresse, pa, cl);          // «create» Commande(p, adresse, pa)
        c.enregistrerPaiement();                                // + genererCode()
        cl.crediterPoints(total);                               // EF-31
        p.vider();
        p = null;                                               // un panier validé ne sert qu'à une commande
        signalerNouvelleCommande(c);
        return c.getNumero();
    }

    /**
     * - calculerDistance(a : Adresse, b : Adresse) : double
     * ServiceCartographie est un acteur externe : SIMULÉ ici par une distance fixe de 5 km
     * (la résidence de Sami est « à 5 km du centre-ville », fil rouge du rapport).
     */
    private double calculerDistance(Adresse a, Adresse b) {
        double distance = 5.0;
        System.out.printf("   [ServiceCartographie simulé] distance(%s -> %s) = %.1f km%n", a, b, distance);
        return distance;
    }

    /** - especesAutorisees(cl : Client, total : double) : boolean — RM-11 et RM-12. */
    private boolean especesAutorisees(Client cl, double total) {
        return total <= PLAFOND_ESPECES && !cl.aRefuseLivraison();
    }

    /** - signalerNouvelleCommande(c : Commande) : void — transmission au restaurant. */
    private void signalerNouvelleCommande(Commande c) {
        System.out.printf("   >> [Notification -> restaurant %s] Nouvelle commande %s%n",
                c.getRestaurant().getNom(), c.getNumero());
    }
}
