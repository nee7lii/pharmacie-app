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
    private final JLabel feedback=Theme.label("",12,false);
    private final JLabel selectedSupplier=Theme.label("–",13,true);
    private final JLabel selectedMedicine=Theme.label("–",13,true);
    private final JLabel stockBefore=Theme.label("–",23,true);
    private final JLabel stockAfter=Theme.label("–",23,true);
    private final JLabel purchaseTotal=Theme.label("0,00 DH",15,true);
    private final JLabel historyCount=Theme.label("",12,false);
    private final JLabel historyDetail=Theme.label("Sélectionnez une réception.",12,false);
    private final JLabel stockCount=Theme.label("",12,false);
    private JTable historyTable;
    private final JTabbedPane tabs=new JTabbedPane();
    private final DateTimeFormatter format=DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public StockPanel(){
        setLayout(new BorderLayout());setBackground(Theme.BG);
        Theme.tabs(tabs);
        Theme.combo(suppliers);
        Theme.combo(medicines);
        Theme.spinner(quantity);
        tabs.addTab("État du stock",buildStock());
        tabs.addTab("Nouvel approvisionnement",buildSupply());
        tabs.addTab("Historique des approvisionnements",buildHistory());
        add(tabs,BorderLayout.CENTER);
        tabs.addChangeListener(e->UiErrors.run(this,this::refresh));
        refresh();
    }

    private JPanel buildStock(){
        JPanel root=Theme.panel(new BorderLayout(0,10),Theme.BG,6);
        JPanel title=Theme.panel(new BorderLayout(),Theme.BG,0);
        title.add(Theme.label("Inventaire et alertes",19,true),BorderLayout.WEST);
        JButton reload=Theme.button("Actualiser",false);reload.addActionListener(e->UiErrors.run(this,this::refresh));
        title.add(reload,BorderLayout.EAST);
        root.add(title,BorderLayout.NORTH);
        JTable table=table(stockModel);
        table.setDefaultRenderer(Object.class, Theme.statusRenderer(4, 2));
        JPanel listing = Theme.card(new BorderLayout(0, 12), 18);
        JPanel stateHeader=Theme.panel(new BorderLayout(8,0),Theme.WHITE,0);
        stateHeader.add(Theme.label("État actuel des médicaments", 17, true), BorderLayout.WEST);
        stockCount.setForeground(Theme.MUTED);
        stateHeader.add(stockCount,BorderLayout.EAST);
        listing.add(stateHeader,BorderLayout.NORTH);
        listing.add(Theme.scroll(table), BorderLayout.CENTER);
        root.add(listing, BorderLayout.CENTER);
        JLabel tip=Theme.label("Rouge : quantité inférieure au seuil minimal. État recalculé après vente ou réception.",12,false);
        tip.setForeground(Theme.MUTED);root.add(tip,BorderLayout.SOUTH);
        return root;
    }

    /** Un formulaire et un aperçu dynamique : la zone de droite a une utilité réelle. */
    private JPanel buildSupply(){
        JPanel root = Theme.panel(new BorderLayout(), Theme.BG, 6);
        JPanel layout = Theme.panel(new GridBagLayout(), Theme.BG, 0);
        JPanel card = Theme.card(new BorderLayout(0, 16), 20);
        JPanel head = Theme.panel(new GridLayout(0,1,0,4),Theme.WHITE,0);
        head.add(Theme.label("Nouvel approvisionnement",17,true));
        card.add(head,BorderLayout.NORTH);
        JPanel form = Theme.panel(new GridBagLayout(), Theme.WHITE, 0);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx=0; c.gridy=0; c.weightx=1;
        c.anchor=GridBagConstraints.NORTHWEST;
        c.fill=GridBagConstraints.HORIZONTAL;
        c.insets=new Insets(2,0,6,0);
        form.add(Theme.label("Fournisseur",12,true),c);
        c.gridy++;
        suppliers.setPreferredSize(new Dimension(285,39));
        form.add(suppliers,c);
        c.gridy++;c.insets=new Insets(13,0,6,0);
        form.add(Theme.label("Médicament",12,true),c);
        c.gridy++;c.insets=new Insets(2,0,6,0);
        medicines.setPreferredSize(new Dimension(285,39));
        form.add(medicines,c);
        c.gridy++;c.insets=new Insets(13,0,6,0);
        form.add(Theme.label("Quantité reçue",12,true),c);
        c.gridy++;c.insets=new Insets(2,0,6,0);
        quantity.setPreferredSize(new Dimension(100,39));
        JPanel amount=Theme.panel(new BorderLayout(),Theme.WHITE,0);
        amount.add(quantity,BorderLayout.WEST);
        form.add(amount,c);
        c.gridy++;c.insets=new Insets(13,0,6,0);
        form.add(Theme.label("Prix unitaire d'achat (DH)",12,true),c);
        c.gridy++;c.insets=new Insets(2,0,4,0);
        purchasePrice.setText("0.00");
        purchasePrice.setPreferredSize(new Dimension(180,39));
        form.add(purchasePrice,c);
        card.add(form,BorderLayout.CENTER);
        JPanel bottom=Theme.panel(new BorderLayout(0,8),Theme.WHITE,0);
        JButton save=Theme.button("+ Enregistrer l'approvisionnement",true);
        save.addActionListener(e->UiErrors.run(this,this::saveSupply));
        JPanel saveHolder=Theme.panel(new FlowLayout(FlowLayout.LEFT,0,0),Theme.WHITE,0);
        saveHolder.add(save);
        bottom.add(saveHolder,BorderLayout.NORTH);
        feedback.setForeground(Theme.MUTED);
        bottom.add(feedback,BorderLayout.SOUTH);
        card.add(bottom,BorderLayout.SOUTH);

        JPanel preview=Theme.card(new BorderLayout(0,15),20);
        JPanel previewHead=Theme.panel(new GridLayout(0,1,0,4),Theme.WHITE,0);
        previewHead.add(Theme.label("Aperçu de la réception",17,true));
        preview.add(previewHead,BorderLayout.NORTH);
        JPanel summary=Theme.panel(new GridBagLayout(),Theme.WHITE,0);
        GridBagConstraints s=new GridBagConstraints();
        s.gridx=0;s.gridy=0;s.weightx=1;s.fill=GridBagConstraints.HORIZONTAL;
        s.insets=new Insets(6,0,5,0);
        JLabel supplierCaption=Theme.label("FOURNISSEUR",10,true);supplierCaption.setForeground(Theme.MUTED);
        summary.add(supplierCaption,s);
        s.gridy++;s.insets=new Insets(0,0,15,0);
        summary.add(selectedSupplier,s);
        s.gridy++;s.insets=new Insets(1,0,5,0);
        JLabel medicineCaption=Theme.label("MÉDICAMENT",10,true);medicineCaption.setForeground(Theme.MUTED);
        summary.add(medicineCaption,s);
        s.gridy++;s.insets=new Insets(0,0,18,0);
        summary.add(selectedMedicine,s);
        JPanel counts=Theme.panel(new GridLayout(1,2,10,0),Theme.WHITE,0);
        JPanel before=Theme.panel(new BorderLayout(0,5),Theme.BG,13);
        JLabel beforeLbl=Theme.label("Stock actuel",11,false);beforeLbl.setForeground(Theme.MUTED);
        before.add(beforeLbl,BorderLayout.NORTH);
        before.add(stockBefore,BorderLayout.CENTER);
        JPanel after=Theme.panel(new BorderLayout(0,5),Theme.PRIMARY_LIGHT,13);
        JLabel afterLbl=Theme.label("Après réception",11,false);afterLbl.setForeground(Theme.MUTED);
        after.add(afterLbl,BorderLayout.NORTH);
        stockAfter.setForeground(Theme.PRIMARY);
        after.add(stockAfter,BorderLayout.CENTER);
        counts.add(before);counts.add(after);
        s.gridy++;s.insets=new Insets(4,0,17,0);
        summary.add(counts,s);
        JPanel total=Theme.panel(new BorderLayout(0,5),Theme.WHITE,0);
        JLabel totalLbl=Theme.label("Coût estimé de la réception",12,false);
        totalLbl.setForeground(Theme.MUTED);
        total.add(totalLbl,BorderLayout.NORTH);
        purchaseTotal.setForeground(Theme.PRIMARY);
        total.add(purchaseTotal,BorderLayout.CENTER);
        s.gridy++;s.insets=new Insets(0,0,8,0);
        summary.add(total,s);
        preview.add(summary,BorderLayout.CENTER);

        GridBagConstraints l=new GridBagConstraints();
        l.gridx=0;l.gridy=0;l.weightx=.57;l.fill=GridBagConstraints.BOTH;
        l.insets=new Insets(0,0,0,7);
        layout.add(card,l);
        GridBagConstraints r=new GridBagConstraints();
        r.gridx=1;r.gridy=0;r.weightx=.43;r.fill=GridBagConstraints.BOTH;
        r.insets=new Insets(0,7,0,0);
        layout.add(preview,r);
        JPanel top=Theme.panel(new BorderLayout(),Theme.BG,0);
        top.add(layout,BorderLayout.NORTH);
        root.add(scrollPage(top),BorderLayout.CENTER);
        responsiveColumns(root, layout, card, preview, 815);

        suppliers.addActionListener(e->updatePreview());
        medicines.addActionListener(e->updatePreview());
        quantity.addChangeListener(e->updatePreview());
        purchasePrice.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e){updatePreview();}
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e){updatePreview();}
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e){updatePreview();}
        });
        updatePreview();
        return root;
    }

    /** Historique consultable à gauche, détail sélectionné à droite. */
    private JPanel buildHistory(){
        JPanel root=Theme.panel(new BorderLayout(0,11),Theme.BG,6);
        JPanel toolbar=Theme.card(new BorderLayout(8,0),13);
        JPanel header=Theme.panel(new GridLayout(0,1,0,4),Theme.WHITE,0);
        header.add(Theme.label("Historique des réceptions",17,true));
        historyCount.setForeground(Theme.MUTED);
        header.add(historyCount);
        toolbar.add(header,BorderLayout.WEST);
        JButton reload=Theme.button("Actualiser l'historique",false);
        reload.addActionListener(e->UiErrors.run(this,this::refresh));
        toolbar.add(reload,BorderLayout.EAST);
        root.add(toolbar,BorderLayout.NORTH);

        JTable table=table(historyModel);
        historyTable=table;
        table.getSelectionModel().addListSelectionListener(e->{
            if(e.getValueIsAdjusting())return;
            int row=table.getSelectedRow();
            if(row<0){historyDetail.setText("Sélectionnez une réception.");return;}
            int r=table.convertRowIndexToModel(row);
            historyDetail.setText("<html><b>Réception n° " + historyModel.getValueAt(r,0)
                    + "</b> &nbsp;·&nbsp; " + historyModel.getValueAt(r,1)
                    + " &nbsp;·&nbsp; Quantité : <b>" + historyModel.getValueAt(r,4)
                    + "</b><br>Fournisseur : <b>" + escapeHtml(historyModel.getValueAt(r,2))
                    + "</b> &nbsp;·&nbsp; Médicament : <b>" + escapeHtml(historyModel.getValueAt(r,3))
                    + "</b></html>");
        });
        JPanel listing=Theme.card(new BorderLayout(0,10),16);
        listing.add(Theme.label("Mouvements enregistrés",15,true),BorderLayout.NORTH);
        JScrollPane tableScroll=Theme.scroll(table);
        tableScroll.setPreferredSize(new Dimension(0,228));
        listing.add(tableScroll,BorderLayout.CENTER);
        JPanel detailCard=Theme.card(new BorderLayout(0,12),16);
        detailCard.add(Theme.label("Détail de la réception",15,true),BorderLayout.NORTH);
        historyDetail.setForeground(Theme.TEXT);
        historyDetail.setVerticalAlignment(SwingConstants.TOP);
        historyDetail.setBorder(BorderFactory.createEmptyBorder(9,4,0,0));
        detailCard.add(historyDetail,BorderLayout.CENTER);
        // Le tableau garde toute la largeur, indispensable pour les noms longs.
        // Le détail reste compact et proche, sans colonne vide supplémentaire.
        historyDetail.setVerticalAlignment(SwingConstants.TOP);
        detailCard.setPreferredSize(new Dimension(0, 140));
        JPanel stack=Theme.panel(new BorderLayout(0,11),Theme.BG,0);
        stack.add(listing,BorderLayout.NORTH);
        stack.add(detailCard,BorderLayout.CENTER);
        JPanel top=Theme.panel(new BorderLayout(),Theme.BG,0);
        top.add(stack,BorderLayout.NORTH);
        root.add(scrollPage(top),BorderLayout.CENTER);
        return root;
    }

    private static void responsiveColumns(JPanel page, JPanel columns,
            JPanel first, JPanel second, int breakpoint) {
        final boolean[] previous={false};
        Runnable adjust=()->{
            boolean stacked=page.getWidth()>0 && page.getWidth()<breakpoint;
            if (previous[0]==stacked)return;
            previous[0]=stacked;
            GridBagLayout grid=(GridBagLayout)columns.getLayout();
            GridBagConstraints a=new GridBagConstraints();
            a.gridx=0;a.gridy=0;a.weightx=stacked?1:.57;a.fill=GridBagConstraints.BOTH;
            a.insets=stacked?new Insets(0,0,10,0):new Insets(0,0,0,7);
            GridBagConstraints b=new GridBagConstraints();
            b.gridx=stacked?0:1;b.gridy=stacked?1:0;
            b.weightx=stacked?1:.43;b.fill=GridBagConstraints.BOTH;
            b.insets=stacked?new Insets(0,0,0,0):new Insets(0,7,0,0);
            grid.setConstraints(first,a);grid.setConstraints(second,b);
            columns.revalidate();columns.repaint();
        };
        page.addComponentListener(new java.awt.event.ComponentAdapter(){
            @Override public void componentResized(java.awt.event.ComponentEvent e){adjust.run();}
        });
    }
    private static JScrollPane scrollPage(JPanel panel){
        JScrollPane scroll=new JScrollPane(panel,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.BG);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        return scroll;
    }
    private static String escapeHtml(Object value){
        return String.valueOf(value).replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }
    private void updatePreview(){
        Option f=(Option)suppliers.getSelectedItem();
        Option m=(Option)medicines.getSelectedItem();
        selectedSupplier.setText(f==null ? "Aucun fournisseur" : f.label);
        selectedMedicine.setText(m==null ? "Aucun médicament" : m.name);
        stockBefore.setText(m==null ? "–" : String.valueOf(m.stock));
        int qty=(Integer)quantity.getValue();
        stockAfter.setText(m==null ? "–" : String.valueOf((long)m.stock+qty));
        try {
            double price=Double.parseDouble(purchasePrice.getText().trim().replace(',','.'));
            if(!Double.isFinite(price)||price<0)throw new NumberFormatException();
            purchaseTotal.setText(String.format(Locale.FRANCE,"%.2f DH",qty*price));
        }catch(NumberFormatException ex){purchaseTotal.setText("Prix à vérifier");}
    }
    private JTable table(DefaultTableModel model){
        JTable table = new JTable(model);
        Theme.table(table);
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
        if (!historyData.isEmpty()) {
            // La première réception est affichée dans le détail dès l'ouverture.
            // Le sélectionneur reste synchronisé grâce au listener du tableau.
            if (historyTable != null && historyTable.getRowCount() > 0)
                historyTable.setRowSelectionInterval(0,0);
        } else historyDetail.setText("Aucune réception enregistrée.");
        historyCount.setText(historyData.size() + (historyData.size()==1 ? " réception enregistrée" : " réceptions enregistrées"));
        int low=0;
        for(Medicine m:medicineData)if(m.quantity<m.threshold)low++;
        stockCount.setText(medicineData.size()+" médicaments  ·  "+low+" en stock faible");
        updatePreview();
    }
    private int selectedId(JComboBox<Option> combo){Option o=(Option)combo.getSelectedItem();return o==null?-1:o.id;}
    private void restore(JComboBox<Option> combo,int id){for(int i=0;i<combo.getItemCount();i++)if(combo.getItemAt(i).id==id){combo.setSelectedIndex(i);return;}}
    private static final class Option {
        final int id;final String label;final String name;final int stock;
        Option(int id,String label){this(id,label,label,0);}
        Option(int id,String label,String name,int stock){this.id=id;this.label=label;this.name=name;this.stock=stock;}
        @Override public String toString(){return label;}
    }
}
