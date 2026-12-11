package controle;

import commandes.Commande;
import comptes.Client;
import comptes.Livreur;
import comptes.Utilisateur;
import paiement.Paiement;

import java.time.LocalDateTime;

/**
 * J3 fig. 12 — «control» CtrlTraitementCommande. Cas « Traiter une commande » :
 * séquences détaillées J3 fig. 07 (accepter, signaler prête) et fig. 08 (refuser).
 */
public class CtrlTraitementCommande {
    private Commande commandeConsultee;

    /** + consulterCommande(numero : String) : String */
    public String consulterCommande(String numero) {
        Commande c = Commande.trouver(numero);                  // c := trouver(numero)
        if (c == null) {
            throw new IllegalArgumentException("Aucune commande " + numero);
        }
        commandeConsultee = c;
        return c.getDetail();                                   // detail := getDetail()
    }

    /** + accepterCommande(c : Commande, temps : int) : Date — renvoie l'heure estimée de retrait. */
    public LocalDateTime accepterCommande(Commande c, int temps) {
        c.accepter(temps);                                      // accepter(tempsPreparation)
        Client cl = c.getClient();                              // cl := getClient()
        LocalDateTime heureRetrait = LocalDateTime.now().plusMinutes(temps);
        notifier(cl, String.format("Commande %s acceptée, prête vers %02d:%02d",
                c.getNumero(), heureRetrait.getHour(), heureRetrait.getMinute()));
        lancerRechercheLivreur(c);
        return heureRetrait;
    }

    /** + refuserCommande(c : Commande) : void — J3 fig. 08. */
    public void refuserCommande(Commande c) {
        c.refuser();                                            // refuser() -> ANNULEE
        Paiement pa = c.getPaiement();                          // pa := getPaiement()
        double montant = c.getMontantTotal();                   // montant := getMontantTotal()
        boolean ok = pa.rembourser(montant);                    // ok := rembourser(montant)
        Client cl = c.getClient();                              // cl := getClient()
        notifier(cl, "Commande " + c.getNumero() + " refusée par le restaurant"
                + (ok ? String.format(", %.3f DT remboursés", montant) : " (rien à rembourser : espèces)"));
    }

    /** + signalerCommandePrete(c : Commande) : void */
    public void signalerCommandePrete(Commande c) {
        c.marquerPrete();                                       // marquerPrete()
        Livreur l = c.getLivreur();                             // l := getLivreur()
        notifier(c.getClient(), "Commande " + c.getNumero() + " prête");
        if (l != null) {
            notifier(l, "Commande " + c.getNumero() + " prête");
        } else {
            System.out.println("   (aucun livreur affecté : cas 'Effectuer une livraison' hors prototype)");
        }
    }

    /** - lancerRechercheLivreur(c : Commande) : void — démarre « Effectuer une livraison », hors prototype. */
    private void lancerRechercheLivreur(Commande c) {
        System.out.println("   (recherche de livreur lancée pour " + c.getNumero()
                + " : cas 'Effectuer une livraison' hors prototype)");
    }

    /** - notifier(u : Utilisateur, message : String) : void */
    private void notifier(Utilisateur u, String message) {
        System.out.println("   >> [Notification -> " + u.getNom() + "] " + message);
    }

    /** Commande ouverte par consulterCommande(), que l'écran repasse aux opérations suivantes. */
    public Commande getCommandeConsultee() {
        return commandeConsultee;
    }
}
