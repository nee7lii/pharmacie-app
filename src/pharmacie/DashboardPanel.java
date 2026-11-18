package pharmacie;

import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;

public class DashboardPanel extends JPanel implements Refreshable {
    private final JLabel count=Theme.label("0",30,true), low=Theme.label("0",30,true);
    private final JLabel clients=Theme.label("0",30,true), fournisseurs=Theme.label("0",30,true);
    private final JLabel lowList=Theme.label("",14,false);
    public DashboardPanel() {
        setLayout(new BorderLayout(0,22));setBackground(Theme.BG);
        JPanel stats=new JPanel(new GridLayout(1,4,14,0));stats.setBackground(Theme.BG);
        stats.add(card("Médicaments",count));stats.add(card("Stock faible",low));
        stats.add(card("Clients",clients));stats.add(card("Fournisseurs",fournisseurs));
        add(stats,BorderLayout.NORTH);
        JPanel body=Theme.panel(new BorderLayout(0,15),Theme.WHITE,22);
        body.add(Theme.label("Alertes de stock",19,true),BorderLayout.NORTH);
        lowList.setVerticalAlignment(SwingConstants.TOP);body.add(lowList,BorderLayout.CENTER);
        JLabel explanation=Theme.label("Données locales de démonstration • MySQL sera connecté après validation du MLD",12,false);explanation.setForeground(Theme.MUTED);body.add(explanation,BorderLayout.SOUTH);
        add(body,BorderLayout.CENTER);refresh();
    }
    private JPanel card(String name,JLabel value){
        JPanel p=Theme.panel(new BorderLayout(0,12),Theme.WHITE,19);JLabel t=Theme.label(name,13,false);t.setForeground(Theme.MUTED);p.add(t,BorderLayout.NORTH);value.setForeground(Theme.PRIMARY);p.add(value,BorderLayout.CENTER);return p;
    }
    @Override public void refresh(){
        java.util.List<Medicine> all=MedicineStore.all();count.setText(String.valueOf(all.size()));
        long n=all.stream().filter(m->m.quantity<m.threshold).count();low.setText(String.valueOf(n));
        clients.setText(String.valueOf(ClientStore.all().size()));
        fournisseurs.setText(String.valueOf(FournisseurStore.all().size()));
        StringBuilder s=new StringBuilder("<html><div style='line-height:180%'>");
        for(Medicine m:all)if(m.quantity<m.threshold) s.append("&#9888; ").append(escape(m.name)).append(" — ").append(m.quantity).append(" unités<br>");
        if(n==0)s.append("Aucune alerte pour le moment.");
        s.append("</div></html>");lowList.setText(s.toString());
    }
    private String escape(String s){return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");}
}
