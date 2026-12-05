package pharmacie;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/** Tableau de bord minimaliste : six indicateurs du cahier des charges et alertes MySQL. */
public final class DashboardPanel extends JPanel implements Refreshable {
    private final JLabel medicines = Theme.label("0", 29, true);
    private final JLabel clients = Theme.label("0", 29, true);
    private final JLabel suppliers = Theme.label("0", 29, true);
    private final JLabel sales = Theme.label("0", 29, true);
    private final JLabel revenue = Theme.label("0,00 DH", 25, true);
    private final JLabel lowStock = Theme.label("0", 29, true);
    private final JLabel stockCount = Theme.label("0 alerte", 12, true);
    private final JPanel alertRows = Theme.panel(new GridBagLayout(), Theme.WHITE, 0);
    private final JLabel stockHealth = Theme.label("—", 27, true);
    private final JLabel stockHealthCaption = Theme.label("Médicaments sans alerte", 12, false);
    private final JProgressBar healthyBar = new JProgressBar(0, 100);

    public DashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        JPanel full = new DashboardContents();
        full.setLayout(new BorderLayout(0, 17));
        full.setBackground(Theme.BG);

        JPanel headingAndStats = Theme.panel(new BorderLayout(0, 16), Theme.BG, 0);
        headingAndStats.add(buildSectionIntro(), BorderLayout.NORTH);
        JPanel stats = Theme.panel(new GridLayout(2, 3, 13, 13), Theme.BG, 0);
        stats.add(metric("Médicaments", medicines, Theme.PRIMARY));
        stats.add(metric("Clients", clients, Theme.PRIMARY));
        stats.add(metric("Fournisseurs", suppliers, Theme.PRIMARY));
        stats.add(metric("Ventes", sales, Theme.PRIMARY));
        stats.add(metric("Chiffre d'affaires", revenue, Theme.PRIMARY));
        stats.add(metric("Stock faible", lowStock, Theme.RED));
        headingAndStats.add(stats, BorderLayout.CENTER);
        full.add(headingAndStats, BorderLayout.NORTH);

        JPanel lower = Theme.panel(new GridBagLayout(), Theme.BG, 0);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx=0; c.gridy=0; c.weightx=.68; c.weighty=1; c.fill=GridBagConstraints.BOTH;
        c.insets=new Insets(0,0,0,12);
        lower.add(buildAlerts(), c);
        c.gridx=1; c.weightx=.32; c.insets=new Insets(0,0,0,0);
        lower.add(buildOverview(), c);
        lower.setPreferredSize(new Dimension(0, 223));
        full.add(lower, BorderLayout.CENTER);
        JScrollPane dashboardScroll = new JScrollPane(full,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        dashboardScroll.setBorder(null);
        dashboardScroll.getViewport().setBackground(Theme.BG);
        dashboardScroll.getVerticalScrollBar().setUnitIncrement(18);
        add(dashboardScroll, BorderLayout.CENTER);
        refresh();
    }

    /** Adaptation aux petites résolutions : les informations restent accessibles par défilement. */
    private static final class DashboardContents extends JPanel implements Scrollable {
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) { return 18; }
        @Override public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) { return Math.max(100, visible.height - 60); }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    private JPanel buildSectionIntro() {
        JPanel line = Theme.panel(new BorderLayout(), Theme.BG, 0);
        JLabel text = Theme.label("Indicateurs clés", 16, true);
        line.add(text, BorderLayout.WEST);
        line.setPreferredSize(new Dimension(0, 32));
        return line;
    }

    private JPanel metric(String title, JLabel value, Color color) {
        JPanel card = Theme.card(new BorderLayout(0, 7), 17);
        JPanel row = Theme.panel(new BorderLayout(), Theme.WHITE, 0);
        JLabel name = Theme.label(title, 13, true);
        name.setForeground(Theme.MUTED);
        JLabel dot = Theme.label("●", 11, true);
        dot.setForeground(color);
        row.add(name, BorderLayout.WEST);row.add(dot,BorderLayout.EAST);
        card.add(row, BorderLayout.NORTH);
        value.setForeground(Theme.TEXT);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildAlerts() {
        JPanel card = Theme.card(new BorderLayout(0, 12), 19);
        JPanel head = Theme.panel(new BorderLayout(8,0), Theme.WHITE, 0);
        JPanel heading = Theme.panel(new GridLayout(0,1,0,5),Theme.WHITE,0);
        heading.add(Theme.label("Alertes de stock", 17, true));
        head.add(heading,BorderLayout.WEST);
        stockCount.setForeground(Theme.RED);
        head.add(stockCount,BorderLayout.EAST);
        card.add(head,BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(alertRows);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.WHITE);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        card.add(scroll,BorderLayout.CENTER);
        return card;
    }

    private JPanel buildOverview() {
        JPanel card = Theme.card(new BorderLayout(0,15), 19);
        JPanel top = Theme.panel(new GridLayout(0,1,0,6),Theme.WHITE,0);
        top.add(Theme.label("État du catalogue",16,true));
        card.add(top,BorderLayout.NORTH);
        JPanel values = Theme.panel(new GridLayout(0,1,0,10),Theme.WHITE,0);
        stockHealth.setForeground(Theme.PRIMARY);
        values.add(stockHealth);
        stockHealthCaption.setForeground(Theme.MUTED);
        values.add(stockHealthCaption);
        healthyBar.setValue(0);
        healthyBar.setForeground(Theme.PRIMARY);
        healthyBar.setBackground(Theme.PRIMARY_LIGHT);
        healthyBar.setBorderPainted(false);
        healthyBar.setPreferredSize(new Dimension(70,8));
        values.add(healthyBar);
        JPanel wrap = Theme.panel(new BorderLayout(),Theme.WHITE,0);
        wrap.add(values,BorderLayout.NORTH);
        card.add(wrap,BorderLayout.CENTER);
        return card;
    }

    @Override public void refresh() {
        DashboardDAO.Summary d = DashboardDAO.load();
        medicines.setText(String.valueOf(d.medicines));
        clients.setText(String.valueOf(d.clients));
        suppliers.setText(String.valueOf(d.suppliers));
        sales.setText(String.valueOf(d.sales));
        lowStock.setText(String.valueOf(d.lowStock));
        NumberFormat money=NumberFormat.getNumberInstance(Locale.FRANCE);
        money.setMinimumFractionDigits(2);money.setMaximumFractionDigits(2);
        revenue.setText(money.format(d.turnover==null?BigDecimal.ZERO:d.turnover)+" DH");
        stockCount.setText(d.lowStock+(d.lowStock==1?" alerte":" alertes"));
        long healthy=Math.max(0L,d.medicines-d.lowStock);
        stockHealth.setText(healthy+" / "+d.medicines);
        int percent=d.medicines==0?0:(int)Math.round(100d*healthy/d.medicines);
        healthyBar.setValue(Math.max(0,Math.min(100,percent)));

        alertRows.removeAll();
        GridBagConstraints c=new GridBagConstraints();
        c.gridx=0;c.weightx=1;c.fill=GridBagConstraints.HORIZONTAL;c.anchor=GridBagConstraints.NORTHWEST;
        if(d.alerts.isEmpty()) {
            JLabel allOk=Theme.label("Aucune alerte de stock pour le moment.",13,false);
            allOk.setForeground(new Color(0x238160));
            c.gridy=0;c.insets=new Insets(18,5,12,5);
            alertRows.add(allOk,c);
        } else {
            int i=0;
            for(DashboardDAO.Alert a:d.alerts) {
                JPanel line=Theme.panel(new BorderLayout(10,0),Theme.WARNING_BG,12);
                JLabel med=Theme.label("!   "+a.medicineName,12,true);
                JLabel amount=Theme.label(a.quantity+" unités  /  seuil "+a.threshold,12,false);
                amount.setForeground(Theme.RED);
                line.add(med,BorderLayout.WEST);line.add(amount,BorderLayout.EAST);
                c.gridy=i++;c.insets=new Insets(3,3,6,3);
                alertRows.add(line,c);
            }
        }
        c.gridy=d.alerts.size()+1;c.weighty=1;c.fill=GridBagConstraints.BOTH;c.insets=new Insets(0,0,0,0);
        alertRows.add(Theme.panel(new BorderLayout(),Theme.WHITE,0),c);
        alertRows.revalidate();alertRows.repaint();
    }
}
