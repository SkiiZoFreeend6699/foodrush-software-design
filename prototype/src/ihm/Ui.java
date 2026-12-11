package ihm;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

/** Thème et petits composants d'affichage partagés par les écrans (aucune logique métier). */
public final class Ui {
    // Palette
    public static final Color ACCENT = new Color(0xFF5A1F);
    public static final Color ACCENT_FONCE = new Color(0xE04812);
    public static final Color ACCENT_CLAIR = new Color(0xFFF1EB);
    public static final Color TEXTE = new Color(0x1F2937);
    public static final Color GRIS = new Color(0x6B7280);
    public static final Color BORD = new Color(0xE5E7EB);
    public static final Color FOND_ZONE = new Color(0xF9FAFB);
    public static final Color VERT = new Color(0x16A34A);
    public static final Color ROUGE = new Color(0xDC2626);
    public static final Color BLEU = new Color(0x2563EB);
    public static final String POLICE = "Segoe UI";

    /** PRINCIPAL : action principale (orange) ; SUCCES : accepter, confirmer (vert) ;
     *  INFO : faire avancer la commande (bleu) ; DANGER : refuser (rouge). */
    public enum Style { PRINCIPAL, SECONDAIRE, SUCCES, INFO, DANGER }

    private Ui() {
    }

    /** Police et couleurs par défaut de toute l'application (à appeler avant de créer les fenêtres). */
    public static void appliquerTheme() {
        Font f = new Font(POLICE, Font.PLAIN, 13);
        for (String cle : new String[]{"Label.font", "Button.font", "ToggleButton.font", "ComboBox.font",
                "Spinner.font", "TextField.font", "FormattedTextField.font",
                "OptionPane.messageFont", "OptionPane.buttonFont"}) {
            UIManager.put(cle, f);
        }
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("Label.foreground", TEXTE);
    }

    // --- Boutons plats aux coins arrondis ---

    public static JButton bouton(String texte, Style style) {
        return new Bouton(texte, style);
    }

    private static final class Bouton extends JButton {
        private final Style style;

        Bouton(String texte, Style style) {
            super(texte);
            this.style = style;
            setFont(new Font(POLICE, Font.BOLD, 13));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(8, 16, 8, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            boolean survol = getModel().isRollover() && isEnabled();
            Color fond;
            Color bord = null;
            Color texte;
            switch (style) {
                case PRINCIPAL:
                    fond = survol ? ACCENT_FONCE : ACCENT;
                    texte = Color.WHITE;
                    break;
                case SUCCES:
                    fond = survol ? VERT.darker() : VERT;
                    texte = Color.WHITE;
                    break;
                case INFO:
                    fond = survol ? BLEU.darker() : BLEU;
                    texte = Color.WHITE;
                    break;
                case DANGER:
                    fond = survol ? ROUGE.darker() : ROUGE;
                    texte = Color.WHITE;
                    break;
                default:
                    fond = survol ? FOND_ZONE : Color.WHITE;
                    bord = BORD;
                    texte = TEXTE;
            }
            if (!isEnabled()) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
            }
            int w = getWidth() - 1;
            int h = getHeight() - 1;
            g2.setColor(fond);
            g2.fillRoundRect(0, 0, w, h, 10, 10);
            if (bord != null) {
                g2.setColor(bord);
                g2.drawRoundRect(0, 0, w, h, 10, 10);
            }
            g2.setColor(texte);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    // --- Tuile de choix (écran d'accueil) ---

    public static JToggleButton tuile(String titre, String sousTitre) {
        return new Tuile(titre, sousTitre);
    }

    private static final class Tuile extends JToggleButton {
        private final String sousTitre;

        Tuile(String titre, String sousTitre) {
            super(titre);
            this.sousTitre = sousTitre;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(200, 74));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            boolean choisi = isSelected();
            int w = getWidth() - 2;
            int h = getHeight() - 2;
            g2.setColor(choisi ? ACCENT_CLAIR : (getModel().isRollover() ? FOND_ZONE : Color.WHITE));
            g2.fillRoundRect(1, 1, w, h, 14, 14);
            g2.setStroke(new BasicStroke(choisi ? 2f : 1f));
            g2.setColor(choisi ? ACCENT : BORD);
            g2.drawRoundRect(1, 1, w, h, 14, 14);
            g2.setFont(new Font(POLICE, Font.BOLD, 15));
            g2.setColor(choisi ? ACCENT_FONCE : TEXTE);
            g2.drawString(getText(), 18, 32);
            g2.setFont(new Font(POLICE, Font.PLAIN, 12));
            g2.setColor(GRIS);
            g2.drawString(sousTitre, 18, 52);
            g2.dispose();
        }
    }

    // --- Zones et titres ---

    static JTextArea zoneTexte(int lignes) {
        JTextArea t = new JTextArea(lignes, 40);
        t.setEditable(false);
        t.setFont(new Font("Consolas", Font.PLAIN, 13));
        t.setBackground(FOND_ZONE);
        t.setForeground(TEXTE);
        t.setMargin(new Insets(10, 12, 10, 12));
        return t;
    }

    /** Champ de saisie avec un contour fin. */
    public static <T extends JComponent> T champ(T c) {
        c.setBorder(BorderFactory.createCompoundBorder(new LineBorder(BORD, 1, true),
                new EmptyBorder(6, 8, 6, 8)));
        return c;
    }

    /** Bordure d'un écran : un titre en gras précédé d'une barre de couleur, sans cadre. */
    static Border cadre(String titre) {
        return new AbstractBorder() {
            @Override
            public Insets getBorderInsets(Component c) {
                return new Insets(50, 18, 14, 18);
            }

            @Override
            public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(ACCENT);
                g2.fillRoundRect(x + 18, y + 16, 4, 22, 4, 4);
                g2.setFont(new Font(POLICE, Font.BOLD, 18));
                g2.setColor(TEXTE);
                g2.drawString(titre, x + 30, y + 34);
                g2.dispose();
            }
        };
    }

    /** Petit titre de section en majuscules grises au-dessus d'un contenu. */
    public static JComponent titre(String titre, JComponent contenu) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.add(etiquette(titre), BorderLayout.NORTH);
        if (contenu instanceof JScrollPane) {
            contenu.setBorder(new LineBorder(BORD, 1, true));
        }
        p.add(contenu, BorderLayout.CENTER);
        return p;
    }

    public static JLabel etiquette(String texte) {
        JLabel l = new JLabel(texte.toUpperCase());
        l.setFont(new Font(POLICE, Font.BOLD, 11));
        l.setForeground(GRIS);
        return l;
    }

    static void erreur(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "FoodRush", JOptionPane.WARNING_MESSAGE);
    }
}
