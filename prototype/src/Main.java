import catalogue.Horaire;
import catalogue.JourSemaine;
import catalogue.Plat;
import catalogue.Restaurant;
import commun.Adresse;
import comptes.Client;
import comptes.LignePanier;
import comptes.Panier;
import comptes.Restaurateur;
import ihm.EcranCommandesRestaurant;
import ihm.EcranPanier;
import ihm.Ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;

/**
 * Prototype FoodRush — cas « Passer une commande » (Client) et « Traiter une commande » (Restaurateur).
 * Écran d'accueil : on choisit l'application (client ou restaurant) et on saisit le nom du compte
 * (« Sami » ou « La Pizzeria »). L'application choisie remplace l'accueil ;
 * quand on la ferme, on revient à l'accueil. Le journal (notifications, changements de statut,
 * systèmes externes simulés) suit la fenêtre ouverte.
 * Données de démonstration : le fil rouge du rapport (Sami, étudiant, 2 pizzas pour 18 DT).
 */
public class Main {
    private static JFrame accueil;   // écran d'accueil (choix de l'application)
    private static JPanel journal;   // zone « Journal », déplacée dans la fenêtre ouverte

    public static void main(String[] args) {
        try {
            // Apparence Windows native : l'apparence Java par défaut laisse des restes de texte
            // sous les boutons quand l'écran est mis à l'échelle (125 %, 150 %…)
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // sinon on garde l'apparence Java par défaut
        }
        Ui.appliquerTheme();
        // Filet de sécurité : sans console (javaw), une erreur imprévue s'affiche quand même
        Thread.setDefaultUncaughtExceptionHandler((thread, e) -> {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Erreur inattendue : " + e,
                    "FoodRush", JOptionPane.ERROR_MESSAGE);
        });
        SwingUtilities.invokeLater(Main::demarrer);
    }

    private static void demarrer() {
        // --- Catalogue ---
        Restaurant pizzeria = new Restaurant("La Pizzeria", "Italienne", 0.15,
                new Adresse("Avenue Habib Bourguiba", "Centre-ville", "1000", 0, 0));
        for (JourSemaine j : JourSemaine.values()) {
            // ouvert toute la journée pour que la démo marche à toute heure
            pizzeria.ajouterHoraire(new Horaire(j, LocalTime.MIN, LocalTime.MAX));
        }
        Plat margherita = new Plat("Pizza Margherita", "Tomate, mozzarella", 9.0);
        Plat reine = new Plat("Pizza Reine", "Jambon, champignons", 9.0);
        Plat boisson = new Plat("Boisson", "Canette 33 cl", 3.0);
        pizzeria.ajouterPlat(margherita);
        pizzeria.ajouterPlat(reine);
        pizzeria.ajouterPlat(boisson);
        Restaurateur gerant = new Restaurateur("Gérant de La Pizzeria", "pizzeria@demo", "-", "-", pizzeria);

        // --- Compte client ---
        Client sami = new Client("Sami", "sami@demo", "-", "-", true);
        Adresse residence = new Adresse("Résidence universitaire", "Cité U", "2000", 0, 0);
        sami.enregistrerAdresse(residence);
        remplirPanier(sami, pizzeria, new LignePanier(margherita, 1), new LignePanier(reine, 1));

        // --- Journal : tout ce qui est écrit sur System.out s'affiche en bas de la fenêtre ---
        JTextArea zoneJournal = new JTextArea(8, 80);
        zoneJournal.setEditable(false);
        zoneJournal.setFont(new Font("Consolas", Font.PLAIN, 12));
        zoneJournal.setBackground(new Color(0x111827));
        zoneJournal.setForeground(new Color(0xE5E7EB));
        zoneJournal.setMargin(new Insets(8, 10, 8, 10));
        zoneJournal.setLineWrap(true);         // pas de défilement horizontal
        zoneJournal.setWrapStyleWord(true);
        System.setOut(new PrintStream(new FluxJournal(zoneJournal), true, StandardCharsets.UTF_8));

        // --- Écran d'accueil (hors modèle) : choix de l'application puis nom du compte ---
        JToggleButton choixClient = Ui.tuile("Application client", "Passer une commande");
        JToggleButton choixResto = Ui.tuile("Application restaurant", "Traiter les commandes reçues");
        choixClient.setSelected(true);
        ButtonGroup groupe = new ButtonGroup();
        groupe.add(choixClient);
        groupe.add(choixResto);
        JLabel lblNom = Ui.etiquette("Nom du client");
        JTextField champNom = Ui.champ(new JTextField("Sami", 15));
        choixClient.addActionListener(e -> { lblNom.setText("NOM DU CLIENT"); champNom.setText("Sami"); });
        choixResto.addActionListener(e -> { lblNom.setText("NOM DU RESTAURANT"); champNom.setText("La Pizzeria"); });
        JButton btnEntrer = Ui.bouton("Entrer", Ui.Style.PRINCIPAL);

        JLabel marque = new JLabel("FoodRush");
        marque.setFont(new Font(Ui.POLICE, Font.BOLD, 30));
        marque.setForeground(Ui.ACCENT);
        JLabel sousTitre = new JLabel("Prototype — choisissez l'application à ouvrir");
        sousTitre.setForeground(Ui.GRIS);
        JPanel entete = new JPanel(new GridLayout(0, 1));
        entete.add(marque);
        entete.add(sousTitre);

        JPanel tuiles = new JPanel(new GridLayout(1, 2, 12, 0));
        tuiles.add(choixClient);
        tuiles.add(choixResto);

        JPanel connexion = new JPanel(new BorderLayout(10, 6));
        connexion.add(lblNom, BorderLayout.NORTH);
        connexion.add(champNom, BorderLayout.CENTER);
        connexion.add(btnEntrer, BorderLayout.EAST);

        JPanel formulaire = new JPanel(new BorderLayout(0, 18));
        formulaire.setBorder(BorderFactory.createEmptyBorder(26, 32, 18, 32));
        formulaire.add(entete, BorderLayout.NORTH);
        formulaire.add(tuiles, BorderLayout.CENTER);
        formulaire.add(connexion, BorderLayout.SOUTH);

        JScrollPane defilement = new JScrollPane(zoneJournal);
        defilement.setBorder(BorderFactory.createEmptyBorder());
        defilement.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        journal = new JPanel(new BorderLayout(0, 6));
        journal.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Ui.BORD),
                BorderFactory.createEmptyBorder(10, 16, 12, 16)));
        journal.add(Ui.etiquette("Journal — notifications, statuts, systèmes externes simulés"), BorderLayout.NORTH);
        journal.add(defilement, BorderLayout.CENTER);

        accueil = new JFrame("FoodRush prototype — accueil");
        accueil.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        accueil.setLayout(new BorderLayout());
        accueil.add(formulaire, BorderLayout.NORTH);
        accueil.add(journal, BorderLayout.CENTER);

        btnEntrer.addActionListener(e -> {
            String nom = champNom.getText().trim();
            if (nom.isEmpty()) {
                JOptionPane.showMessageDialog(accueil, "Saisissez un nom de compte.",
                        "FoodRush", JOptionPane.WARNING_MESSAGE);
            } else if (choixClient.isSelected() && nom.equalsIgnoreCase(sami.getNom())) {
                ouvrirAppliClient(sami, residence, pizzeria, margherita, reine, boisson);
            } else if (choixResto.isSelected() && nom.equalsIgnoreCase(pizzeria.getNom())) {
                ouvrirFenetre("Application restaurant — " + pizzeria.getNom(),
                        new EcranCommandesRestaurant(gerant.getNom()));
            } else {
                JOptionPane.showMessageDialog(accueil, "Compte introuvable : " + nom,
                        "FoodRush", JOptionPane.ERROR_MESSAGE);
            }
        });
        accueil.getRootPane().setDefaultButton(btnEntrer);
        accueil.setSize(720, 600);
        accueil.setLocationRelativeTo(null);
        accueil.setVisible(true);
    }

    /** Application client : le dialogue EcranPanier + une barre de démo pour remplir le panier. */
    private static void ouvrirAppliClient(Client sami, Adresse residence, Restaurant pizzeria,
                                          Plat margherita, Plat reine, Plat boisson) {
        EcranPanier ecranClient = new EcranPanier(sami, residence);

        // Barre de démonstration (hors modèle : remplace le cas « Composer son panier »)
        JButton btnPizzas = Ui.bouton("2 pizzas (18 DT)", Ui.Style.SECONDAIRE);
        JButton btnBoisson = Ui.bouton("1 boisson (3 DT) — teste RM-05", Ui.Style.SECONDAIRE);
        btnPizzas.addActionListener(e -> {
            remplirPanier(sami, pizzeria, new LignePanier(margherita, 1), new LignePanier(reine, 1));
            ecranClient.afficherPanier();
        });
        btnBoisson.addActionListener(e -> {
            remplirPanier(sami, pizzeria, new LignePanier(boisson, 1));
            ecranClient.afficherPanier();
        });
        JPanel demo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        demo.setBorder(BorderFactory.createEmptyBorder(12, 10, 0, 10));
        demo.add(Ui.etiquette("Remplir le panier (démo)"));
        demo.add(btnPizzas);
        demo.add(btnBoisson);

        JPanel contenu = new JPanel(new BorderLayout());
        contenu.add(demo, BorderLayout.NORTH);
        contenu.add(ecranClient, BorderLayout.CENTER);
        ouvrirFenetre("Application client — " + sami.getNom(), contenu);
    }

    /**
     * Ouvre une application à la place de l'accueil : l'accueil est caché et le journal
     * passe dans la nouvelle fenêtre. Quand on ferme cette fenêtre, on revient à l'accueil.
     */
    private static void ouvrirFenetre(String titre, JComponent contenu) {
        JFrame f = new JFrame("FoodRush — " + titre);
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Barre du haut : marque + qui est connecté, et retour à l'accueil (même effet que la croix)
        JLabel marque = new JLabel("FoodRush");
        marque.setFont(new Font(Ui.POLICE, Font.BOLD, 18));
        marque.setForeground(Ui.ACCENT);
        JLabel connecte = new JLabel(titre);
        connecte.setForeground(Ui.GRIS);
        JPanel gauche = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        gauche.add(marque);
        gauche.add(connecte);
        JButton btnChanger = Ui.bouton("← Changer d'application", Ui.Style.SECONDAIRE);
        btnChanger.addActionListener(e -> f.dispose());
        JPanel barre = new JPanel(new BorderLayout());
        barre.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Ui.BORD),
                BorderFactory.createEmptyBorder(10, 6, 10, 14)));
        barre.add(gauche, BorderLayout.WEST);
        barre.add(btnChanger, BorderLayout.EAST);

        f.setLayout(new BorderLayout());
        f.add(barre, BorderLayout.NORTH);
        f.add(contenu, BorderLayout.CENTER);
        f.add(journal, BorderLayout.SOUTH);   // le journal quitte l'accueil
        f.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                accueil.add(journal, BorderLayout.CENTER);   // le journal revient à l'accueil
                accueil.setVisible(true);
            }
        });
        f.setSize(760, 860);
        f.setLocationRelativeTo(null);
        accueil.setVisible(false);
        f.setVisible(true);
    }

    private static void remplirPanier(Client cl, Restaurant r, LignePanier... lignes) {
        Panier p = new Panier(r);
        for (LignePanier lp : lignes) {
            p.ajouterLigne(lp);
        }
        cl.setPanier(p);
    }

    /** Flux qui recopie chaque ligne écrite sur System.out dans la zone « Journal ». */
    private static class FluxJournal extends OutputStream {
        private final JTextArea zone;
        private final ByteArrayOutputStream tampon = new ByteArrayOutputStream();

        FluxJournal(JTextArea zone) {
            this.zone = zone;
        }

        @Override
        public void write(int b) {
            tampon.write(b);
            if (b == '\n') {
                String ligne = tampon.toString(StandardCharsets.UTF_8);
                tampon.reset();
                SwingUtilities.invokeLater(() -> {
                    zone.append(ligne);
                    zone.setCaretPosition(zone.getDocument().getLength());
                });
            }
        }
    }
}
