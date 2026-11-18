package pharmacie;

import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;

public class LoginFrame extends JFrame {
    public LoginFrame() {
        super("PharmaCare — Connexion");
        setDefaultCloseOperation(EXIT_ON_CLOSE); setSize(900,560); setMinimumSize(new Dimension(690,470)); setLocationRelativeTo(null);
        JPanel root = new JPanel(new GridLayout(1,2)); setContentPane(root);
        JPanel brand = Theme.panel(new GridBagLayout(),Theme.PRIMARY,25);
        JPanel brandText = Theme.panel(new GridLayout(0,1,0,18),Theme.PRIMARY,0);
        JLabel logo=new JLabel("✚  PharmaCare");logo.setFont(Theme.font(34,true)); logo.setForeground(Color.WHITE);
        JLabel sub=new JLabel("Gestion moderne de pharmacie");sub.setFont(Theme.font(17,false));sub.setForeground(Color.WHITE);
        brandText.add(logo); brandText.add(sub); brand.add(brandText);root.add(brand);
        JPanel right=Theme.panel(new GridBagLayout(),Theme.BG,24);root.add(right);
        JPanel form=Theme.panel(new GridLayout(0,1,0,12),Theme.WHITE,34);
        form.setPreferredSize(new Dimension(325,340));
        JLabel title=Theme.label("Bienvenue",25,true);
        JLabel hint=Theme.label("Connectez-vous à votre espace",13,false);hint.setForeground(Theme.MUTED);
        JTextField login=Theme.field(18);JPasswordField pwd=new JPasswordField(18);pwd.setFont(Theme.font(14,false));pwd.setBorder(login.getBorder());
        JButton go=Theme.button("Se connecter",true);
        form.add(title);form.add(hint);form.add(Theme.label("Identifiant",12,true));form.add(login);form.add(Theme.label("Mot de passe",12,true));form.add(pwd);form.add(go);
        right.add(form);
        getRootPane().setDefaultButton(go);
        go.addActionListener(e -> {
            char[] secret=pwd.getPassword();
            try {
                if (UserDAO.authenticate(login.getText().trim(), secret)) {
                    MainFrame main = new MainFrame();
                    dispose();
                    main.setVisible(true);
                } else JOptionPane.showMessageDialog(this,"Identifiant ou mot de passe incorrect.","Connexion refusée",JOptionPane.WARNING_MESSAGE);
            } catch(DataError ex) {
                Session.clear();
                JOptionPane.showMessageDialog(this,ex.getMessage(),"Erreur de connexion MySQL",JOptionPane.ERROR_MESSAGE);
            } finally {java.util.Arrays.fill(secret,'\0');pwd.setText("");}
        });
    }
}
