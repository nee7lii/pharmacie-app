package pharmacie;

import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {
    private final CardLayout cards=new CardLayout();
    private final JPanel pages=new JPanel(cards);
    private final Map<String,JButton> menu = new LinkedHashMap<>();
    private final JLabel header=Theme.label("Tableau de bord",25,true);
    public MainFrame() {
        super("PharmaCare — Gestion de pharmacie"); setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1170,740); setMinimumSize(new Dimension(960,620)); setLocationRelativeTo(null);
        JPanel root=new JPanel(new BorderLayout());setContentPane(root);root.setBackground(Theme.BG);
        JPanel side=Theme.panel(new BorderLayout(),Theme.WHITE,18); side.setPreferredSize(new Dimension(235,0));side.setBorder(BorderFactory.createMatteBorder(0,0,0,1,Theme.LINE));root.add(side,BorderLayout.WEST);
        JLabel brand=Theme.label("✚  PharmaCare",23,true);brand.setForeground(Theme.PRIMARY);brand.setBorder(new EmptyBorder(20,10,26,0));side.add(brand,BorderLayout.NORTH);
        JPanel nav=Theme.panel(new GridLayout(0,1,0,8),Theme.WHITE,8);
        String[] labels={"Tableau de bord","Médicaments","Clients","Fournisseurs","Ventes","Stock"};
        for(String text:labels) {
            JButton b=Theme.button(text,false);b.setHorizontalAlignment(SwingConstants.LEFT);b.setBorder(new EmptyBorder(13,12,13,10));
            b.addActionListener(e->showPage(text));menu.put(text,b);nav.add(b);
        }
        JPanel navWrap=Theme.panel(new BorderLayout(),Theme.WHITE,0);navWrap.add(nav,BorderLayout.NORTH);side.add(navWrap,BorderLayout.CENTER);
        JButton logout=Theme.button("Déconnexion",false);logout.addActionListener(e->{Session.clear();dispose();new LoginFrame().setVisible(true);});
        JPanel bottom=Theme.panel(new BorderLayout(),Theme.WHITE,15);bottom.add(logout);side.add(bottom,BorderLayout.SOUTH);
        JPanel content=Theme.panel(new BorderLayout(0,22),Theme.BG,28);root.add(content,BorderLayout.CENTER);
        JPanel top=Theme.panel(new BorderLayout(),Theme.BG,0);top.add(header,BorderLayout.WEST);
        JLabel account=Theme.label(Session.login()+"  •  "+Session.role(),13,false);account.setForeground(Theme.MUTED);top.add(account,BorderLayout.EAST);content.add(top,BorderLayout.NORTH);
        pages.setBackground(Theme.BG);
        pages.add(new DashboardPanel(),"Tableau de bord");pages.add(new MedicinePanel(),"Médicaments");
        pages.add(new ContactPanel(false),"Clients");
        pages.add(new ContactPanel(true),"Fournisseurs");
        pages.add(new SalePanel(),"Ventes");
        pages.add(new StockPanel(),"Stock");
        content.add(pages,BorderLayout.CENTER);showPage("Tableau de bord");
    }
    private JPanel placeholder(String title) {
        JPanel p=Theme.panel(new GridBagLayout(),Theme.WHITE,30);
        JLabel l=Theme.label(title+" — à développer dans la prochaine étape",17,true);p.add(l);return p;
    }
    private void showPage(String page) {
        header.setText(page);cards.show(pages,page);
        for(Map.Entry<String,JButton> e:menu.entrySet()){
            boolean active=e.getKey().equals(page);e.getValue().setBackground(active?Theme.PRIMARY_LIGHT:Theme.WHITE);
            e.getValue().setForeground(active?Theme.PRIMARY:Theme.MUTED);
        }
        // Refresh page content when selected.
        for(Component component:pages.getComponents()) if(component.isVisible() && component instanceof Refreshable) ((Refreshable)component).refresh();
    }
}
interface Refreshable {void refresh();}
