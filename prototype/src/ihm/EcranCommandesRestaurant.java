package ihm;

import controle.CtrlTraitementCommande;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;

/**
 * J3 fig. 12 — «boundary» EcranCommandesRestaurant (application restaurant), version graphique Swing.
 * Opérations publiques du modèle : consulterCommande(numero), accepterCommande(temps),
 * refuserCommande(), signalerCommandePrete().
 */
public class EcranCommandesRestaurant extends JPanel {
    private final CtrlTraitementCommande ctrl = new CtrlTraitementCommande(); // --> CtrlTraitementCommande

    // Composants graphiques
    private final JTextField champNumero = new JTextField("CMD-0001", 10);
    private final JTextArea zoneDetail = Ui.zoneTexte(10);
    private final JSpinner champTemps = new JSpinner(new SpinnerNumberModel(20, 1, 120, 5));
    private final JButton btnAccepter = Ui.bouton("Accepter", Ui.Style.SUCCES);
    private final JButton btnRefuser = Ui.bouton("Refuser", Ui.Style.DANGER);
    private final JButton btnPrete = Ui.bouton("Signaler prête", Ui.Style.INFO);
    private final JLabel message = new JLabel(" ");

    private String numeroOuvert;

    public EcranCommandesRestaurant(String nomRestaurateur) {
        setLayout(new BorderLayout(14, 14));
        setBorder(Ui.cadre("Commandes reçues — " + nomRestaurateur));

        JButton btnOuvrir = Ui.bouton("Ouvrir la commande", Ui.Style.SECONDAIRE);
        Ui.champ(champNumero);
        JPanel recherche = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        recherche.add(new JLabel("Numéro"));
        recherche.add(champNumero);
        recherche.add(btnOuvrir);

        JPanel temps = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        temps.add(new JLabel("Temps de préparation (min)"));
        temps.add(champTemps);
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        boutons.add(btnRefuser);
        boutons.add(btnAccepter);
        boutons.add(btnPrete);
        JPanel actions = new JPanel(new BorderLayout(0, 12));
        actions.add(temps, BorderLayout.NORTH);
        actions.add(boutons, BorderLayout.SOUTH);

        message.setFont(new Font(Ui.POLICE, Font.BOLD, 13));
        message.setForeground(Ui.VERT);

        JPanel bas = new JPanel(new BorderLayout(0, 10));
        bas.add(actions, BorderLayout.NORTH);
        bas.add(message, BorderLayout.SOUTH);

        add(recherche, BorderLayout.NORTH);
        add(Ui.titre("Détail de la commande", new JScrollPane(zoneDetail)), BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);

        btnOuvrir.addActionListener(e -> consulterCommande(champNumero.getText().trim().toUpperCase()));
        champNumero.addActionListener(e -> consulterCommande(champNumero.getText().trim().toUpperCase()));
        btnAccepter.addActionListener(e -> accepterCommande((Integer) champTemps.getValue()));
        btnRefuser.addActionListener(e -> refuserCommande());
        btnPrete.addActionListener(e -> signalerCommandePrete());

        activerActions(false);
    }

    /** + consulterCommande(numero : String) : void */
    public void consulterCommande(String numero) {
        if (numero.isEmpty()) {
            Ui.erreur(this, "Saisissez un numéro de commande (ex. CMD-0001).");
            return;
        }
        try {
            zoneDetail.setText(ctrl.consulterCommande(numero));
            numeroOuvert = numero;
            activerActions(true);
            message.setText(" ");
        } catch (IllegalArgumentException e) {
            zoneDetail.setText("");
            activerActions(false);
            Ui.erreur(this, e.getMessage());
        }
    }

    /** + accepterCommande(temps : int) : void */
    public void accepterCommande(int temps) {
        try {
            LocalDateTime h = ctrl.accepterCommande(ctrl.getCommandeConsultee(), temps);
            rafraichir();
            message.setText(String.format("Heure estimée de retrait : %02d:%02d", h.getHour(), h.getMinute()));
        } catch (IllegalStateException e) {
            Ui.erreur(this, e.getMessage());
        }
    }

    /** + refuserCommande() : void */
    public void refuserCommande() {
        try {
            ctrl.refuserCommande(ctrl.getCommandeConsultee());
            rafraichir();
            message.setText("Commande annulée.");
        } catch (IllegalStateException e) {
            Ui.erreur(this, e.getMessage());
        }
    }

    /** + signalerCommandePrete() : void */
    public void signalerCommandePrete() {
        try {
            ctrl.signalerCommandePrete(ctrl.getCommandeConsultee());
            rafraichir();
            message.setText("Livreur attendu.");
        } catch (IllegalStateException e) {
            Ui.erreur(this, e.getMessage());
        }
    }

    /** Réaffiche la commande ouverte pour montrer son nouveau statut. */
    private void rafraichir() {
        zoneDetail.setText(ctrl.consulterCommande(numeroOuvert));
    }

    private void activerActions(boolean actif) {
        champTemps.setEnabled(actif);
        btnAccepter.setEnabled(actif);
        btnRefuser.setEnabled(actif);
        btnPrete.setEnabled(actif);
    }
}
