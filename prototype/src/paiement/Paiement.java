package paiement;

import commun.ModePaiement;

import java.time.LocalDateTime;

/**
 * J3 fig. 15 — Paiement.
 * « payer() et rembourser(montant) passent par SystemePaiement pour la carte et le portefeuille ;
 *   un paiement en espèces ne rembourse pas » (justification J3, 7.3).
 * SystemePaiement est un acteur externe : il est SIMULÉ ici (il accorde toujours).
 */
public class Paiement {
    private ModePaiement mode;
    private double montant;
    private LocalDateTime dateHeure;
    private double montantRembourse;

    /** + «create» Paiement(mode : ModePaiement, montant : double) */
    public Paiement(ModePaiement mode, double montant) {
        this.mode = mode;
        this.montant = montant;
        this.dateHeure = LocalDateTime.now();
        this.montantRembourse = 0.0;
    }

    /** + payer() : boolean */
    public boolean payer() {
        switch (mode) {
            case CARTE:
                System.out.printf("   [SystemePaiement simulé] debiterCarte(%.3f DT) -> accord%n", montant);
                return true;
            case PORTEFEUILLE:
                System.out.printf("   [SystemePaiement simulé] debiterPortefeuille(%.3f DT) -> accord%n", montant);
                return true;
            default: // ESPECES : rien n'est débité, le livreur encaisse à la livraison
                return true;
        }
    }

    /** + rembourser(montant : double) : boolean */
    public boolean rembourser(double montant) {
        if (mode == ModePaiement.ESPECES) {
            return false; // rien n'a été débité
        }
        montantRembourse += montant;
        System.out.printf("   [SystemePaiement simulé] rembourser(%.3f DT) -> confirmé%n", montant);
        return true;
    }

    public ModePaiement getMode() {
        return mode;
    }
}
