package pharmacie;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Connexion : deux panneaux clairs, sans modifier l'authentification. */
public final class LoginFrame extends JFrame {
    public LoginFrame() {
        super("PharmaCare — Connexion");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(LogoMark.icon(64));
        setSize(980, 625);
        setMinimumSize(new Dimension(810, 560));
        setLocationRelativeTo(null);
        JPanel root = Theme.panel(new GridBagLayout(), Theme.BG, 22);
        setContentPane(root);

        JPanel shell = new JPanel(new GridLayout(1, 2, 0, 0));
        shell.setBackground(Theme.WHITE);
        shell.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        shell.setPreferredSize(new Dimension(840, 475));
        shell.add(buildWelcome());
        shell.add(buildForm());
        root.add(shell);
    }

    private JPanel buildWelcome() {
        Color pale = new Color(0xEAF7F5);
        JPanel left = Theme.panel(new BorderLayout(), pale, 40);
        JPanel brand = Theme.panel(new FlowLayout(FlowLayout.LEFT, 12, 0), pale, 0);
        LogoMark cross = new LogoMark(38);
        JLabel name = Theme.label("PharmaCare", 23, true);
        brand.add(cross);brand.add(name);
        left.add(brand, BorderLayout.NORTH);

        JPanel center = Theme.panel(new GridBagLayout(), pale, 0);
        JPanel texts = Theme.panel(new GridLayout(0, 1, 0, 13), pale, 0);
        texts.add(Theme.label("Votre pharmacie,", 29, true));
        texts.add(Theme.label("en toute simplicité.", 29, true));
        JPanel features = Theme.panel(new GridLayout(0, 1, 0, 11), pale, 0);
        for (String text : new String[]{"Médicaments et clients", "Ventes et approvisionnements", "Stocks et alertes"}) {
            JLabel label = Theme.label("✓   " + text, 13, false);
            label.setForeground(Theme.TEXT);
            features.add(label);
        }
        JPanel body = Theme.panel(new BorderLayout(0, 30), pale, 0);
        body.add(texts, BorderLayout.NORTH);
        body.add(features, BorderLayout.CENTER);
        center.add(body);
        left.add(center, BorderLayout.CENTER);
        return left;
    }

    private JPanel buildForm() {
        JPanel right = Theme.panel(new BorderLayout(), Theme.WHITE, 40);

        JPanel body = Theme.panel(new GridBagLayout(), Theme.WHITE, 0);
        JPanel form = Theme.panel(new GridBagLayout(), Theme.WHITE, 0);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx=0;c.gridy=0;c.weightx=1;c.fill=GridBagConstraints.HORIZONTAL;
        form.add(Theme.label("Connexion", 30, true),c);
        JTextField login=Theme.field(18);
        JPasswordField password=Theme.passwordField(18);
        c.gridy++;c.insets=new Insets(26,0,8,0);
        form.add(Theme.label("Identifiant",12,true),c);
        c.gridy++;c.insets=new Insets(0,0,22,0);
        form.add(login,c);
        c.gridy++;c.insets=new Insets(0,0,8,0);
        form.add(Theme.label("Mot de passe",12,true),c);
        c.gridy++;c.insets=new Insets(0,0,27,0);
        form.add(password,c);

        JButton signIn=Theme.button("Se connecter",true);
        signIn.setPreferredSize(new Dimension(180,46));
        c.gridy++;c.insets=new Insets(0,0,0,0);
        form.add(signIn,c);
        body.add(form);
        right.add(body,BorderLayout.CENTER);

        getRootPane().setDefaultButton(signIn);
        signIn.addActionListener(e -> {
            char[] secret = password.getPassword();
            try {
                if (UserDAO.authenticate(login.getText().trim(), secret)) {
                    MainFrame main = new MainFrame();
                    dispose();
                    main.setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this,"Identifiant ou mot de passe incorrect.",
                            "Connexion refusée",JOptionPane.WARNING_MESSAGE);
                }
            } catch (DataError ex) {
                Session.clear();
                JOptionPane.showMessageDialog(this,ex.getMessage(),
                        "Erreur de connexion MySQL",JOptionPane.ERROR_MESSAGE);
            } finally {
                java.util.Arrays.fill(secret,'\0');
                password.setText("");
            }
        });
        return right;
    }
}
