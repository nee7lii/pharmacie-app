package pharmacie;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/** Espace de gestion clair : navigation lisible et commandes fonctionnelles. */
public final class MainFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel pages = new JPanel(cards);
    private final Map<String, JButton> menu = new LinkedHashMap<>();
    private final JLabel title = Theme.label("Tableau de bord", 25, true);
    private final JLabel location = Theme.label("Accueil  /  Tableau de bord", 12, false);
    private static final String[] TITLES = {
            "Tableau de bord", "Médicaments", "Clients", "Fournisseurs", "Ventes", "Stock"};

    public MainFrame() {
        super("PharmaCare — Gestion de pharmacie");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(LogoMark.icon(64));
        setSize(1300, 825);
        setMinimumSize(new Dimension(990, 665));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        setContentPane(root);
        root.add(buildSidebar(), BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Theme.BG);
        right.add(buildTopBar(), BorderLayout.NORTH);
        root.add(right, BorderLayout.CENTER);

        JPanel workspace = Theme.panel(new BorderLayout(0, 12), Theme.BG, 17);
        JPanel heading = Theme.panel(new GridLayout(0, 1, 0, 3), Theme.BG, 0);
        title.setForeground(Theme.TEXT);
        heading.add(title);
        workspace.add(heading, BorderLayout.NORTH);

        pages.setOpaque(false);
        pages.add(new DashboardPanel(), TITLES[0]);
        pages.add(new MedicinePanel(), TITLES[1]);
        pages.add(new ContactPanel(false), TITLES[2]);
        pages.add(new ContactPanel(true), TITLES[3]);
        pages.add(new SalePanel(), TITLES[4]);
        pages.add(new StockPanel(), TITLES[5]);
        workspace.add(pages, BorderLayout.CENTER);
        right.add(workspace, BorderLayout.CENTER);
        showPage(TITLES[0]);
    }

    private JPanel buildTopBar() {
        JPanel top = Theme.panel(new BorderLayout(15, 0), Theme.WHITE, 0);
        top.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, Theme.LINE), new EmptyBorder(0, 27, 0, 27)));
        top.setPreferredSize(new Dimension(0, 62));
        location.setForeground(Theme.MUTED);
        top.add(location, BorderLayout.WEST);

        JPanel info = Theme.panel(new FlowLayout(FlowLayout.RIGHT, 10, 0), Theme.WHITE, 0);
        JPanel user = Theme.panel(new GridLayout(0, 1, 0, 1), Theme.WHITE, 0);
        JLabel login = Theme.label(Session.login(), 12, true);
        JLabel role = Theme.label(Session.role(), 10, false);
        role.setForeground(Theme.MUTED);
        user.add(login);user.add(role);
        info.add(user);
        top.add(info, BorderLayout.EAST);
        return top;
    }

    private JPanel buildSidebar() {
        JPanel side = Theme.panel(new BorderLayout(), Theme.NAV, 0);
        side.setPreferredSize(new Dimension(238, 0));
        side.setBorder(new MatteBorder(0, 0, 0, 1, Theme.LINE));

        JPanel brand = Theme.panel(new BorderLayout(0, 13), Theme.NAV, 24);
        JPanel logo = Theme.panel(new FlowLayout(FlowLayout.LEFT, 11, 0), Theme.NAV, 0);
        LogoMark cross = new LogoMark(38);
        JLabel name = Theme.label("PharmaCare", 20, true);
        logo.add(cross);logo.add(name);
        brand.add(logo, BorderLayout.NORTH);
        side.add(brand, BorderLayout.NORTH);

        JPanel navigation = Theme.panel(new BorderLayout(), Theme.NAV, 0);
        JPanel content = Theme.panel(new BorderLayout(0, 14), Theme.NAV, 0);
        content.setBorder(new EmptyBorder(12, 13, 0, 13));
        JPanel links = Theme.panel(new GridLayout(0, 1, 0, 7), Theme.NAV, 0);
        for (int i = 0; i < TITLES.length; i++) {
            final String page = TITLES[i];
            JButton button = new NavButton(page);
            button.addActionListener(e -> showPage(page));
            menu.put(page, button);
            links.add(button);
        }
        content.add(links, BorderLayout.CENTER);
        navigation.add(content, BorderLayout.NORTH);
        side.add(navigation, BorderLayout.CENTER);

        JPanel footer = Theme.panel(new BorderLayout(0, 11), Theme.NAV, 17);
        footer.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 0, 0, 0, Theme.LINE), new EmptyBorder(17, 13, 19, 13)));
        JButton logout = new NavButton("Déconnexion");
        logout.addActionListener(e -> {
            Session.clear();
            dispose();
            new LoginFrame().setVisible(true);
        });
        footer.add(logout, BorderLayout.SOUTH);
        side.add(footer, BorderLayout.SOUTH);
        return side;
    }

    private void showPage(String page) {
        title.setText(page);
        location.setText("PharmaCare  /  " + page);
        cards.show(pages, page);
        for (Map.Entry<String, JButton> entry : menu.entrySet()) {
            boolean selected = entry.getKey().equals(page);
            entry.getValue().setBackground(selected ? Theme.PRIMARY_LIGHT : Theme.NAV);
            entry.getValue().setForeground(selected ? Theme.PRIMARY : Theme.NAV_MUTED);
        }
        for (Component component : pages.getComponents()) {
            if (component.isVisible() && component instanceof Refreshable)
                UiErrors.run(this, () -> ((Refreshable) component).refresh());
        }
    }

    private static final class NavButton extends JButton {
        NavButton(String text) {
            super(text);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(Theme.font(13, true));
            setForeground(Theme.NAV_MUTED);
            setBackground(Theme.NAV);
            // Texte seul : sans pictogramme, avec une marge lisible.
            setBorder(new EmptyBorder(13, 22, 13, 7));
            setOpaque(false);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D c = (Graphics2D) g.create();
            c.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = getBackground();
            if (getModel().isRollover() && fill.equals(Theme.NAV)) fill = Theme.NAV_HOVER;
            c.setColor(fill);
            c.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 13, 13);
            if (fill.equals(Theme.PRIMARY_LIGHT)) {
                c.setColor(Theme.PRIMARY);
                c.fillRoundRect(0, 11, 3, Math.max(3, getHeight() - 22), 3, 3);
            }
            c.dispose();
            super.paintComponent(g);
        }
    }
}
interface Refreshable { void refresh(); }
