package pharmacie;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** État des stocks, réception fournisseur et historique JDBC/MySQL. */
public final class StockPanel extends JPanel implements Refreshable {
    private final DefaultTableModel stockModel=new DefaultTableModel(
            new Object[]{"ID","Médicament","Quantité","Seuil minimal","État"},0){
        @Override public boolean isCellEditable(int row,int column){return false;}
    };
    private final DefaultTableModel historyModel=new DefaultTableModel(
            new Object[]{"N°","Date","Fournisseur","Médicament","Quantité"},0){
        @Override public boolean isCellEditable(int row,int column){return false;}
    };
    private final JComboBox<Option> suppliers=new JComboBox<>(), medicines=new JComboBox<>();
    private final JSpinner quantity=new JSpinner(new SpinnerNumberModel(1,1,1000000,1));
    private final JTextField purchasePrice=Theme.field(12);
    private final JLabel feedback=Theme.label("Les réceptions mettent le stock à jour dans MySQL.",12,false);
    private final JTabbedPane tabs=new JTabbedPane();
    private final DateTimeFormatter format=DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public StockPanel(){
        setLayout(new BorderLayout());setBackground(Theme.BG);
        tabs.setFont(Theme.font(14,true));
        tabs.addTab("État du stock",buildStock());
        tabs.addTab("Nouvel approvisionnement",buildSupply());
        tabs.addTab("Historique des approvisionnements",buildHistory());
        add(tabs,BorderLayout.CENTER);
        tabs.addChangeListener(e->UiErrors.run(this,this::refresh));
        refresh();
    }

    private JPanel buildStock(){
        JPanel root=Theme.panel(new BorderLayout(0,15),Theme.BG,14);
        JPanel title=Theme.panel(new BorderLayout(),Theme.BG,0);
        title.add(Theme.label("Inventaire et alertes",19,true),BorderLayout.WEST);
        JButton reload=Theme.button("Actualiser",false);reload.addActionListener(e->UiErrors.run(this,this::refresh));
        title.add(reload,BorderLayout.EAST);
        root.add(title,BorderLayout.NORTH);
        JTable table=table(stockModel);
        table.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable t,Object v,boolean selected,boolean focus,int row,int col){
                super.getTableCellRendererComponent(t,v,selected,focus,row,col);
                setBorder(BorderFactory.createEmptyBorder(0,10,0,10));
                setBackground(selected?Theme.PRIMARY_LIGHT:(row%2==0?Theme.WHITE:Theme.BG));
                setForeground("FAIBLE".equals(t.getValueAt(row,4))?Theme.RED:Theme.TEXT);
                return this;
            }
        });
        root.add(new JScrollPane(table),BorderLayout.CENTER);
        JLabel tip=Theme.label("Rouge : quantité inférieure au seuil minimal. État recalculé après vente ou réception.",12,false);
        tip.setForeground(Theme.MUTED);root.add(tip,BorderLayout.SOUTH);
        return root;
    }

    private JPanel buildSupply(){
        JPanel root=Theme.panel(new BorderLayout(),Theme.BG,14);
        JPanel card=Theme.panel(new BorderLayout(0,24),Theme.WHITE,26);
        card.add(Theme.label("Enregistrer une réception fournisseur",19,true),BorderLayout.NORTH);
        JPanel form=Theme.panel(new GridBagLayout(),Theme.WHITE,0);
        GridBagConstraints c=new GridBagConstraints(); c.insets=new Insets(9,8,9,8); c.anchor=GridBagConstraints.WEST;
        c.fill=GridBagConstraints.HORIZONTAL;
        c.gridx=0;c.gridy=0;c.weightx=0;form.add(Theme.label("Fournisseur :",14,true),c);
        c.gridx=1;c.weightx=1;form.add(suppliers,c);
        c.gridx=0;c.gridy=1;c.weightx=0;form.add(Theme.label("Médicament :",14,true),c);
        c.gridx=1;c.weightx=1;form.add(medicines,c);
        c.gridx=0;c.gridy=2;c.weightx=0;form.add(Theme.label("Quantité reçue :",14,true),c);
        c.gridx=1;c.weightx=1;form.add(quantity,c);
        c.gridx=0;c.gridy=3;c.weightx=0;form.add(Theme.label("Prix d'achat (DH) :",14,true),c);
        c.gridx=1;c.weightx=1;purchasePrice.setText("0.00");form.add(purchasePrice,c);
        card.add(form,BorderLayout.CENTER);
        JPanel bottom=Theme.panel(new BorderLayout(0,14),Theme.WHITE,0);
        JButton save=Theme.button("+ Enregistrer l'approvisionnement",true);
        save.addActionListener(e->UiErrors.run(this,this::saveSupply));
        JPanel btn=Theme.panel(new FlowLayout(FlowLayout.LEFT,0,0),Theme.WHITE,0);btn.add(save);
        bottom.add(btn,BorderLayout.NORTH);
        feedback.setForeground(Theme.MUTED);bottom.add(feedback,BorderLayout.SOUTH);
        card.add(bottom,BorderLayout.SOUTH);
        JPanel wrap=Theme.panel(new BorderLayout(),Theme.BG,0);wrap.add(card,BorderLayout.NORTH);
        root.add(wrap,BorderLayout.CENTER);
        return root;
    }

    private JPanel buildHistory(){
        JPanel root=Theme.panel(new BorderLayout(0,14),Theme.BG,14);
        JPanel title=Theme.panel(new BorderLayout(),Theme.BG,0);
        title.add(Theme.label("Historique des réceptions",19,true),BorderLayout.WEST);
        JButton reload=Theme.button("Actualiser l'historique",false);reload.addActionListener(e->UiErrors.run(this,this::refresh));
        title.add(reload,BorderLayout.EAST);root.add(title,BorderLayout.NORTH);
        root.add(new JScrollPane(table(historyModel)),BorderLayout.CENTER);
        return root;
    }

    private JTable table(DefaultTableModel model){
        JTable table=new JTable(model);table.setRowHeight(38);table.setFont(Theme.font(13,false));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(Theme.font(13,true));table.getTableHeader().setBackground(Theme.PRIMARY_LIGHT);
        table.setGridColor(Theme.LINE);table.setShowVerticalLines(false);
        return table;
    }

    private void saveSupply(){
        Option f=(Option)suppliers.getSelectedItem(),m=(Option)medicines.getSelectedItem();
        if(f==null || m==null){JOptionPane.showMessageDialog(this,"Ajoutez d'abord un fournisseur et un médicament.");return;}
        Supply result;
        try {
            double price = Double.parseDouble(purchasePrice.getText().trim().replace(',', '.'));
            if (!Double.isFinite(price) || price < 0 || price > 99999999.99)
                throw new IllegalArgumentException("Prix d'achat invalide.");
            result = SupplyStore.receive(f.id, m.id, (Integer) quantity.getValue(), price);
        } catch (DataError ex) {
            UiErrors.show(this, ex);return;
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,"Vérifiez la quantité et le prix d'achat.","Saisie incorrecte",JOptionPane.WARNING_MESSAGE);
            return;
        }
        // Le COMMIT est terminé : confirmer avant de rafraîchir l'écran.
        feedback.setText("Réception n°"+result.id+" enregistrée : stock "+result.stockBefore+" → "+result.stockAfter+" unités.");
        JOptionPane.showMessageDialog(this,"Approvisionnement enregistré.\n"+result.medicineName+" : "+result.stockBefore+" → "+result.stockAfter+" unités.");
        quantity.setValue(1);
        UiErrors.run(this, this::refresh);
    }

    @Override public void refresh(){
        int supplierId=selectedId(suppliers),medicineId=selectedId(medicines);
        // Charger les données avant de modifier les tableaux et les listes déroulantes.
        java.util.List<Fournisseur> supplierData = FournisseurStore.all();
        java.util.List<Medicine> medicineData = MedicineStore.all();
        java.util.List<Supply> historyData = SupplyStore.all();
        suppliers.removeAllItems();for(Fournisseur f:supplierData)suppliers.addItem(new Option(f.id,f.nom));
        medicines.removeAllItems();for(Medicine m:medicineData)medicines.addItem(new Option(m.id,m.name+" (stock : "+m.quantity+")"));
        restore(suppliers,supplierId);restore(medicines,medicineId);
        stockModel.setRowCount(0);
        for(Medicine m:medicineData)stockModel.addRow(new Object[]{m.id,m.name,m.quantity,m.threshold,m.quantity<m.threshold?"FAIBLE":"OK"});
        historyModel.setRowCount(0);
        for(Supply s:historyData)historyModel.addRow(new Object[]{s.id,s.date.format(format),s.supplierName,s.medicineName,s.quantity});
    }
    private int selectedId(JComboBox<Option> combo){Option o=(Option)combo.getSelectedItem();return o==null?-1:o.id;}
    private void restore(JComboBox<Option> combo,int id){for(int i=0;i<combo.getItemCount();i++)if(combo.getItemAt(i).id==id){combo.setSelectedIndex(i);return;}}
    private static final class Option {
        final int id;final String label;
        Option(int id,String label){this.id=id;this.label=label;}
        @Override public String toString(){return label;}
    }
}
