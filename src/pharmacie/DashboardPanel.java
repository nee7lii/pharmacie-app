package pharmacie;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/** Les six indicateurs demandés par le cahier des charges. */
public class DashboardPanel extends JPanel implements Refreshable {
    private final JLabel count = Theme.label("0", 28, true);
    private final JLabel clients = Theme.label("0", 28, true);
    private final JLabel fournisseurs = Theme.label("0", 28, true);
    private final JLabel ventes = Theme.label("0", 28, true);
    private final JLabel chiffreAffaires = Theme.label("0,00 DH", 25, true);
    private final JLabel low = Theme.label("0", 28, true);
    private final JLabel lowList = Theme.label("", 14, false);

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.BG);
        JPanel stats = new JPanel(new GridLayout(2, 3, 14, 14));
        stats.setBackground(Theme.BG);
        stats.add(card("Médicaments", count));
        stats.add(card("Clients", clients));
        stats.add(card("Fournisseurs", fournisseurs));
        stats.add(card("Ventes", ventes));
        stats.add(card("Chiffre d'affaires", chiffreAffaires));
        stats.add(card("Stock faible", low));
        add(stats, BorderLayout.NORTH);

        JPanel body = Theme.panel(new BorderLayout(0, 15), Theme.WHITE, 22);
        body.add(Theme.label("Alertes de stock", 19, true), BorderLayout.NORTH);
        lowList.setVerticalAlignment(SwingConstants.TOP);
        JScrollPane alertScroll = new JScrollPane(lowList);
        alertScroll.setBorder(null);
        alertScroll.getViewport().setBackground(Theme.WHITE);
        body.add(alertScroll, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
        refresh();
    }

    private JPanel card(String name, JLabel value) {
        JPanel p = Theme.panel(new BorderLayout(0, 8), Theme.WHITE, 16);
        JLabel title = Theme.label(name, 13, false);
        title.setForeground(Theme.MUTED);
        p.add(title, BorderLayout.NORTH);
        value.setForeground(Theme.PRIMARY);
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    @Override public void refresh() {
        // Charger d'abord : conserver l'affichage précédent si MySQL est indisponible.
        DashboardDAO.Summary d = DashboardDAO.load();
        count.setText(String.valueOf(d.medicines));
        clients.setText(String.valueOf(d.clients));
        fournisseurs.setText(String.valueOf(d.suppliers));
        ventes.setText(String.valueOf(d.sales));
        low.setText(String.valueOf(d.lowStock));
        NumberFormat money = NumberFormat.getNumberInstance(Locale.FRANCE);
        money.setMinimumFractionDigits(2);
        money.setMaximumFractionDigits(2);
        chiffreAffaires.setText(money.format(d.turnover == null ? BigDecimal.ZERO : d.turnover) + " DH");
        StringBuilder text = new StringBuilder("<html><div style='line-height:180%'>");
        for (DashboardDAO.Alert a : d.alerts) {
            text.append("&#9888; ").append(escape(a.medicineName))
                    .append(" — ").append(a.quantity)
                    .append(" unités (seuil : ").append(a.threshold).append(")<br>");
        }
        if (d.alerts.isEmpty()) text.append("Aucune alerte pour le moment.");
        text.append("</div></html>");
        lowList.setText(text.toString());
    }

    private static String escape(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
