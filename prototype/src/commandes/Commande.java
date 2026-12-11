package commandes;

import catalogue.Restaurant;
import commun.Adresse;
import commun.ModePaiement;
import comptes.Client;
import comptes.LignePanier;
import comptes.Livreur;
import comptes.Panier;
import paiement.Paiement;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * J3 fig. 15 — Commande.
 * Seules les opérations utilisées par « Passer une commande » et « Traiter une commande »
 * sont implémentées. Chaque changement d'état respecte la machine à états (J2 fig. 13).
 */
public class Commande {
    /** Registre en mémoire, support de l'opération de classe trouver(numero) (pas de BD dans le prototype). */
    private static final Map<String, Commande> REGISTRE = new LinkedHashMap<>();
    private static int compteur = 0;

    private final String numero;                 // {readOnly}
    private LocalDateTime dateHeure;
    private StatutCommande statut;
    private double montantPlats;
    private double reduction;
    private double distanceKm;
    private double fraisLivraison;
    private int tempsPreparation;
    private String codeConfirmation;             // {readOnly} : fixé une seule fois par genererCode()

    private final Client client;                 // Commande * --> 1 Client
    private final Restaurant restaurant;         // Commande * --> 1 Restaurant
    private final Adresse adresse;               // Commande * --> 1 Adresse
    private final List<LigneCommande> lignes = new ArrayList<>(); // 1 *--> 1..* LigneCommande
    private Livreur livreur;                     // Commande * --> 0..1 Livreur
    private final Paiement paiement;             // Commande 1 --> 1 Paiement

    /** + «create» Commande(p : Panier, a : Adresse, pa : Paiement) — + le client (voir README, écarts). */
    public Commande(Panier p, Adresse a, Paiement pa, Client cl) {
        this.numero = String.format("CMD-%04d", ++compteur);
        this.dateHeure = LocalDateTime.now();
        this.client = cl;
        this.restaurant = p.getRestaurant();
        this.adresse = a;
        this.paiement = pa;
        this.montantPlats = p.getMontantPlats();
        this.reduction = p.getReduction();
        this.distanceKm = p.getDistanceKm();
        this.fraisLivraison = p.getFraisLivraison();
        // loop pour chaque ligne du panier : «create» LigneCommande(lp)
        for (LignePanier lp : p.getLignes()) {
            lignes.add(new LigneCommande(lp));
        }
        REGISTRE.put(numero, this);
    }

    /** + {static} trouver(numero : String) : Commande */
    public static Commande trouver(String numero) {
        return REGISTRE.get(numero);
    }

    /** + enregistrerPaiement() : void — [*] --> Payée ou À payer à la livraison, puis genererCode(). */
    public void enregistrerPaiement() {
        if (paiement.getMode() == ModePaiement.ESPECES) {
            changerStatut(StatutCommande.A_PAYER_A_LA_LIVRAISON);
        } else {
            changerStatut(StatutCommande.PAYEE);
        }
        codeConfirmation = genererCode();
    }

    /** - genererCode() : String — code de confirmation à 4 chiffres (EF-14). */
    private String genererCode() {
        return String.format("%04d", new Random().nextInt(10000));
    }

    /** - changerStatut(s : StatutCommande) : void — seul point de modification du statut. */
    private void changerStatut(StatutCommande s) {
        System.out.printf("   [Commande %s] statut : %s -> %s%n", numero, statut == null ? "(création)" : statut, s);
        this.statut = s;
    }

    /** + getDetail() : String — plats, quantités, montants. */
    public String getDetail() {
        StringBuilder sb = new StringBuilder();
        sb.append("Commande ").append(numero).append(" - statut ").append(statut).append('\n');
        sb.append("Client : ").append(client.getNom()).append(" - livraison : ").append(adresse).append('\n');
        for (LigneCommande lc : lignes) {
            sb.append("  ").append(lc).append('\n');
        }
        sb.append(String.format("  Paiement : %s - total %.3f DT", paiement.getMode(), getMontantTotal()));
        return sb.toString();
    }

    /** + accepter(tempsPreparation : int) : void — Payée / À payer --> Acceptée --> En préparation. */
    public void accepter(int tempsPreparation) {
        exigerStatut("accepter", StatutCommande.PAYEE, StatutCommande.A_PAYER_A_LA_LIVRAISON);
        this.tempsPreparation = tempsPreparation;
        changerStatut(StatutCommande.ACCEPTEE);
        changerStatut(StatutCommande.EN_PREPARATION);
    }

    /** + refuser() : void — Payée / À payer --> Annulée. */
    public void refuser() {
        exigerStatut("refuser", StatutCommande.PAYEE, StatutCommande.A_PAYER_A_LA_LIVRAISON);
        changerStatut(StatutCommande.ANNULEE);
    }

    /** + marquerPrete() : void — En préparation --> Prête (signalerCommandePrête()). */
    public void marquerPrete() {
        exigerStatut("marquer prete", StatutCommande.EN_PREPARATION);
        changerStatut(StatutCommande.PRETE);
    }

    /** + getMontantTotal() : double — /montantTotal de l'analyse. */
    public double getMontantTotal() {
        return montantPlats - reduction + fraisLivraison;
    }

    /** + getClient() : Client */
    public Client getClient() {
        return client;
    }

    /** + getRestaurant() : Restaurant */
    public Restaurant getRestaurant() {
        return restaurant;
    }

    /** + getLivreur() : Livreur — null tant que « Effectuer une livraison » n'a pas affecté de livreur. */
    public Livreur getLivreur() {
        return livreur;
    }

    /** + getPaiement() : Paiement */
    public Paiement getPaiement() {
        return paiement;
    }

    public String getNumero() {
        return numero;
    }

    public StatutCommande getStatut() {
        return statut;
    }

    public int getTempsPreparation() {
        return tempsPreparation;
    }

    /** Garde de transition : refuse toute transition absente du diagramme d'états. */
    private void exigerStatut(String action, StatutCommande... autorises) {
        for (StatutCommande s : autorises) {
            if (statut == s) {
                return;
            }
        }
        throw new IllegalStateException("Action impossible (" + action + ") : la commande est au statut " + statut);
    }
}
