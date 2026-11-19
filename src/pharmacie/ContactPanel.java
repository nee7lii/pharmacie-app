package pharmacie;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Clients et fournisseurs : formulaires, recherche et protection des données. */
public class ContactPanel extends JPanel implements Refreshable {
    private final boolean fournisseurs;
    private final DefaultTableModel model;
    private final JTable table;
    private final JTextField search = Theme.field(19);

    public ContactPanel(boolean fournisseurs) {
        this.fournisseurs = fournisseurs;
        String[] headers = fournisseurs
                ? new String[]{"ID", "Nom", "Téléphone", "E-mail", "Adresse"}
                : new String[]{"ID", "Nom", "Prénom", "Téléphone", "E-mail", "Adresse"};
        model = new DefaultTableModel(headers, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(model);
        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.BG);

        JPanel actions = Theme.panel(new BorderLayout(12, 0), Theme.BG, 0);
        JPanel left = Theme.panel(new FlowLayout(FlowLayout.LEFT, 8, 0), Theme.BG, 0);
        left.add(Theme.label("Rechercher :", 13, true));
        left.add(search);
        JButton find = Theme.button("Chercher", false);
        find.addActionListener(e -> UiErrors.run(this, this::refresh));
        left.add(find);
        actions.add(left, BorderLayout.WEST);

        JPanel buttons = Theme.panel(new FlowLayout(FlowLayout.RIGHT, 7, 0), Theme.BG, 0);
        JButton add = Theme.button("+ Ajouter", true);
        JButton edit = Theme.button("Modifier", false);
        JButton delete = Theme.button("Supprimer", false);
        buttons.add(add); buttons.add(edit); buttons.add(delete);
        actions.add(buttons, BorderLayout.EAST);
        add(actions, BorderLayout.NORTH);

        table.setRowHeight(38);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFont(Theme.font(13, false));
        table.getTableHeader().setFont(Theme.font(13, true));
        table.getTableHeader().setBackground(Theme.PRIMARY_LIGHT);
        table.setShowVerticalLines(false);
        table.setGridColor(Theme.LINE);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                setBackground(selected ? Theme.PRIMARY_LIGHT : (row % 2 == 0 ? Theme.WHITE : Theme.BG));
                setForeground(Theme.TEXT);
                return this;
            }
        });
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        scroll.getViewport().setBackground(Theme.WHITE);
        add(scroll, BorderLayout.CENTER);

        add.addActionListener(e -> UiErrors.run(this, () -> editContact(null)));
        edit.addActionListener(e -> UiErrors.run(this, () -> { Row r = selected(); if (r != null) editContact(r); }));
        delete.addActionListener(e -> UiErrors.run(this, this::deleteSelected));
        search.addActionListener(e -> UiErrors.run(this, this::refresh));
        refresh();
    }

    private static final class Row {
        final int id;
        final String nom, prenom, tel, email, adresse;
        Row(int id, String nom, String prenom, String tel, String email, String adresse) {
            this.id = id; this.nom = safe(nom); this.prenom = safe(prenom);
            this.tel = safe(tel); this.email = safe(email); this.adresse = safe(adresse);
        }
        String fullName() { return (nom + " " + prenom).trim(); }
    }

    private static String safe(String s) { return s == null ? "" : s; }

    private List<Row> all() {
        List<Row> rows = new ArrayList<>();
        if (fournisseurs) {
            for (Fournisseur f : FournisseurStore.all())
                rows.add(new Row(f.id, f.nom, "", f.telephone, f.email, f.adresse));
        } else {
            for (Client c : ClientStore.all())
                rows.add(new Row(c.id, c.nom, c.prenom, c.telephone, c.email, c.adresse));
        }
        return rows;
    }

    private Row selected() {
        int index = table.getSelectedRow();
        if (index < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez une ligne dans le tableau.");
            return null;
        }
        int id = (Integer) model.getValueAt(table.convertRowIndexToModel(index), 0);
        for (Row r : all()) if (r.id == id) return r;
        throw new DataError("Cet élément n'existe plus. Actualisez la liste.");
    }

    private void deleteSelected() {
        Row r = selected();
        if (r == null) return;
        if (JOptionPane.showConfirmDialog(this, "Supprimer « " + r.fullName() + " » ?",
                "Confirmer", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        // Contrôle applicatif + contrainte FK SQL : les deux protègent l'intégrité.
        if (!fournisseurs && SaleStore.hasClient(r.id)) {
            JOptionPane.showMessageDialog(this, "Ce client figure dans une vente : suppression refusée.");
            return;
        }
        if (fournisseurs && SupplyStore.hasSupplier(r.id)) {
            JOptionPane.showMessageDialog(this, "Ce fournisseur figure dans un approvisionnement : suppression refusée.");
            return;
        }
        if (fournisseurs) FournisseurStore.delete(r.id);
        else ClientStore.delete(r.id);
        refresh();
    }

    private void editContact(Row existing) {
        JTextField nom = Theme.field(20), prenom = Theme.field(20);
        JTextField tel = Theme.field(20), email = Theme.field(20), adresse = Theme.field(20);
        if (existing != null) {
            nom.setText(existing.nom); prenom.setText(existing.prenom);
            tel.setText(existing.tel); email.setText(existing.email); adresse.setText(existing.adresse);
        }
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 10));
        if (fournisseurs) {
            addField(form, "Nom *", nom);
        } else {
            addField(form, "Nom *", nom);
            addField(form, "Prénom *", prenom);
        }
        addField(form, "Téléphone", tel);
        addField(form, "E-mail", email);
        addField(form, "Adresse", adresse);

        while (true) {
            int result = JOptionPane.showConfirmDialog(this, form, existing == null ? "Ajouter" : "Modifier",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;
            String n = nom.getText().trim(), p = prenom.getText().trim();
            String t = tel.getText().trim(), e = email.getText().trim(), a = adresse.getText().trim();
            if (n.isEmpty() || (!fournisseurs && p.isEmpty())) {
                warn("Le nom" + (fournisseurs ? "" : " et le prénom") + " est obligatoire.");
                continue;
            }
            if (n.length() > (fournisseurs ? 150 : 100) || p.length() > 100 || t.length() > 20
                    || e.length() > 150 || a.length() > 255) {
                warn("Un champ dépasse la taille autorisée (nom/prénom, téléphone 20, e-mail 150, adresse 255).");
                continue;
            }
            if (!e.isEmpty() && !e.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                warn("L'adresse e-mail n'est pas valide.");
                continue;
            }
            try {
                if (existing == null) {
                    if (fournisseurs) FournisseurStore.add(n, t, e, a);
                    else ClientStore.add(n, p, t, e, a);
                } else {
                    if (fournisseurs) FournisseurStore.update(existing.id, n, t, e, a);
                    else ClientStore.update(existing.id, n, p, t, e, a);
                }
            } catch (DataError ex) {
                UiErrors.show(this, ex);
                continue; // Garder les valeurs du formulaire pour les corriger.
            }
            UiErrors.run(this, this::refresh);
            return;
        }
    }

    private static void addField(JPanel panel, String label, JTextField input) {
        panel.add(new JLabel(label)); panel.add(input);
    }
    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Saisie incorrecte", JOptionPane.WARNING_MESSAGE);
    }

    @Override public void refresh() {
        List<Row> rows = all(); // Ne pas effacer le tableau avant une lecture SQL réussie.
        String q = search.getText().trim().toLowerCase(Locale.ROOT);
        model.setRowCount(0);
        for (Row r : rows) {
            if (q.isEmpty() || r.fullName().toLowerCase(Locale.ROOT).contains(q)
                    || String.valueOf(r.id).equals(q)) {
                if (fournisseurs) model.addRow(new Object[]{r.id, r.nom, r.tel, r.email, r.adresse});
                else model.addRow(new Object[]{r.id, r.nom, r.prenom, r.tel, r.email, r.adresse});
            }
        }
    }
}
