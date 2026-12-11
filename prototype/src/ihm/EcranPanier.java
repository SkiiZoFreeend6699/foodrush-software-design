package ihm;

import commun.Adresse;
import commun.ModePaiement;
import comptes.Client;
import comptes.LignePanier;
import comptes.Panier;
import controle.CtrlCommande;

import javax.swing.*;
import java.awt.*;

/**
 * J3 fig. 12 — «boundary» EcranPanier (application client), version graphique Swing.
 * Opérations publiques du modèle : validerPanier(), confirmerCommande(mode).
 * Le dialogue ne contient aucune règle métier : il affiche et transmet au contrôle.
 */
public class EcranPanier extends JPanel {
    private final CtrlCommande ctrl = new CtrlCommande();   // EcranPanier --> CtrlCommande
    private final Client cl;          // client connecté (session)
    private final Adresse adresse;    // adresse de livraison sélectionnée (pré-condition du cas)

    // Composants graphiques
    private final JTextArea zonePanier = Ui.zoneTexte(7);
    private final JTextArea zoneRecap = Ui.zoneTexte(8);
    private final JButton btnValider = Ui.bouton("Valider le panier", Ui.Style.SUCCES);
    private final JComboBox<ModePaiement> choixMode = new JComboBox<>(ModePaiement.values());
    private final JButton btnConfirmer = Ui.bouton("Confirmer la commande", Ui.Style.SUCCES);

    public EcranPanier(Client cl, Adresse adresse) {
        this.cl = cl;
        this.adresse = adresse;

        setLayout(new BorderLayout(14, 14));
        setBorder(Ui.cadre("Mon panier"));

        JLabel livraison = new JLabel("Livraison à : " + adresse);
        livraison.setForeground(Ui.GRIS);
        JPanel actionPanier = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actionPanier.add(btnValider);

        JPanel haut = new JPanel(new BorderLayout(8, 10));
        haut.add(livraison, BorderLayout.NORTH);
        haut.add(Ui.titre("Articles", new JScrollPane(zonePanier)), BorderLayout.CENTER);
        haut.add(actionPanier, BorderLayout.SOUTH);

        JPanel paiement = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        paiement.add(new JLabel("Moyen de paiement"));
        paiement.add(choixMode);
        paiement.add(btnConfirmer);

        JPanel bas = new JPanel(new BorderLayout(8, 10));
        bas.add(Ui.titre("Récapitulatif", new JScrollPane(zoneRecap)), BorderLayout.CENTER);
        bas.add(paiement, BorderLayout.SOUTH);

        add(haut, BorderLayout.NORTH);
        add(bas, BorderLayout.CENTER);

        btnValider.addActionListener(e -> validerPanier());
        btnConfirmer.addActionListener(e -> confirmerCommande((ModePaiement) choixMode.getSelectedItem()));

        afficherPanier();
    }

    /** + validerPanier() : void */
    public void validerPanier() {
        try {
            double total = ctrl.validerPanier(cl, adresse);
            afficherRecapitulatif(total);
            activerPaiement(true);
        } catch (IllegalStateException e) {
            zoneRecap.setText("");
            activerPaiement(false);
            Ui.erreur(this, e.getMessage() + "\nRetour au panier.");
        }
    }

    /** + confirmerCommande(mode : ModePaiement) : void */
    public void confirmerCommande(ModePaiement mode) {
        try {
            String numero = ctrl.confirmerCommande(mode);
            activerPaiement(false);
            afficherPanier();
            afficherConfirmation(numero);
        } catch (IllegalStateException e) {
            Ui.erreur(this, e.getMessage());
        }
    }

    /** Rafraîchit l'affichage du panier (appelé aussi après un remplissage de démonstration). */
    public void afficherPanier() {
        Panier p = cl.getPanier();
        StringBuilder sb = new StringBuilder();
        if (p == null || p.getLignes().isEmpty()) {
            sb.append("(panier vide)");
        } else {
            sb.append("Restaurant : ").append(p.getRestaurant().getNom()).append("\n\n");
            for (LignePanier lp : p.getLignes()) {
                sb.append(String.format("%d x %-22s %7.3f DT%n",
                        lp.getQuantite(), lp.getPlat().getNom(), lp.calculerSousTotal()));
            }
        }
        zonePanier.setText(sb.toString());
        zoneRecap.setText("");
        activerPaiement(false);
        btnValider.setEnabled(p != null && !p.getLignes().isEmpty());
    }

    private void afficherRecapitulatif(double total) {
        Panier p = cl.getPanier();
        zoneRecap.setText(String.format(
                "Montant des plats               %8.3f DT%n"
              + "Réduction étudiante (RM-06)    -%8.3f DT%n"
              + "Livraison (RM-01..04, %.1f km)   %8.3f DT%n"
              + "------------------------------------------%n"
              + "TOTAL                           %8.3f DT%n",
                p.getMontantPlats(), p.getReduction(), p.getDistanceKm(), p.getFraisLivraison(), total));
    }

    private void afficherConfirmation(String numero) {
        zoneRecap.setText("Commande confirmée : " + numero + "\n\nPoints de fidélité : " + cl.getPointsFidelite());
        JOptionPane.showMessageDialog(this,
                "Commande confirmée : " + numero + "\nPoints de fidélité : " + cl.getPointsFidelite(),
                "FoodRush", JOptionPane.INFORMATION_MESSAGE);
    }

    private void activerPaiement(boolean actif) {
        choixMode.setEnabled(actif);
        btnConfirmer.setEnabled(actif);
    }
}
