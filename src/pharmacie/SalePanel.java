package pharmacie;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.IOException;
import java.nio.file.Path;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Panier, validation JDBC et historique des ventes en MySQL. */
public final class SalePanel extends JPanel implements Refreshable {
    private final JComboBox<ClientChoice> clients=new JComboBox<>();
    private final JComboBox<MedicineChoice> medicines=new JComboBox<>();
    private final JSpinner quantity=new JSpinner(new SpinnerNumberModel(1,1,100000,1));
    private final DefaultTableModel cartModel=new DefaultTableModel(new Object[]{"ID","Médicament","Qté","Prix unitaire (DH)","Sous-total (DH)"},0){
        @Override public boolean isCellEditable(int r,int c){return false;}
    };
    private final DefaultTableModel historyModel=new DefaultTableModel(new Object[]{"N°","Date","Client","Articles","Montant (DH)"},0){
        @Override public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable cartTable=new JTable(cartModel),historyTable=new JTable(historyModel);
    private JScrollPane cartScroll;
    private final JLabel cartCount = Theme.label("Panier vide", 12, false);
    private final JLabel historyCount = Theme.label("", 12, false);
    private final List<Sale.Line> cart=new ArrayList<>();
    private final JLabel totalLabel=Theme.label("Total : 0,00 DH",19,true);
    private final JTextArea detail=new JTextArea();
    private final DateTimeFormatter dateFormat=DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private List<Sale> historyCache = new ArrayList<>();
    private boolean refreshing=false;
    public SalePanel(){
        setLayout(new BorderLayout());setBackground(Theme.BG);
        JTabbedPane tabs=new JTabbedPane();Theme.tabs(tabs);
        tabs.addTab("Nouvelle vente",newSaleTab());tabs.addTab("Historique des ventes",historyTab());
        add(tabs,BorderLayout.CENTER);refresh();
        tabs.addChangeListener(e->{if(tabs.getSelectedIndex()==1)UiErrors.run(this,this::reloadHistory);});
    }
    /** Disposition de caisse : la sélection et le panier sont visibles côte à côte. */
    private JPanel newSaleTab(){
        JPanel page = Theme.panel(new BorderLayout(), Theme.BG, 6);
        JPanel columns = Theme.panel(new GridBagLayout(), Theme.BG, 0);

        JPanel form = Theme.card(new BorderLayout(0, 18), 19);
        JPanel formHead = Theme.panel(new GridLayout(0, 1, 0, 4), Theme.WHITE, 0);
        formHead.add(Theme.label("Préparer la vente", 17, true));
        form.add(formHead, BorderLayout.NORTH);

        JPanel fields = Theme.panel(new GridBagLayout(), Theme.WHITE, 0);
        GridBagConstraints f = new GridBagConstraints();
        f.gridx = 0; f.gridy = 0; f.weightx = 1;
        f.fill = GridBagConstraints.HORIZONTAL; f.anchor = GridBagConstraints.NORTHWEST;
        f.insets = new Insets(2, 0, 7, 0);
        fields.add(Theme.label("Client", 12, true), f);
        f.gridy++;
        Theme.combo(clients);
        clients.setPreferredSize(new Dimension(205, 39));
        fields.add(clients, f);
        f.gridy++; f.insets = new Insets(12, 0, 7, 0);
        fields.add(Theme.label("Médicament", 12, true), f);
        f.gridy++; f.insets = new Insets(2, 0, 7, 0);
        Theme.combo(medicines);
        medicines.setPreferredSize(new Dimension(205, 39));
        fields.add(medicines, f);
        f.gridy++; f.insets = new Insets(12, 0, 7, 0);
        fields.add(Theme.label("Quantité", 12, true), f);
        f.gridy++; f.insets = new Insets(2, 0, 6, 0);
        JPanel qtyActions = Theme.panel(new BorderLayout(10, 0), Theme.WHITE, 0);
        Theme.spinner(quantity);
        quantity.setPreferredSize(new Dimension(92, 39));
        qtyActions.add(quantity, BorderLayout.WEST);
        JButton add = Theme.button("+ Au panier", true);
        add.addActionListener(e -> UiErrors.run(this, this::addToCart));
        qtyActions.add(add, BorderLayout.CENTER);
        fields.add(qtyActions, f);
        form.add(fields, BorderLayout.CENTER);

        JPanel basket = Theme.card(new BorderLayout(0, 13), 18);
        JPanel basketHead = Theme.panel(new BorderLayout(8, 0), Theme.WHITE, 0);
        basketHead.add(Theme.label("Panier de la vente", 17, true), BorderLayout.WEST);
        cartCount.setForeground(Theme.MUTED);
        basketHead.add(cartCount, BorderLayout.EAST);
        basket.add(basketHead, BorderLayout.NORTH);
        Theme.table(cartTable);
        cartScroll = Theme.scroll(cartTable);
        cartScroll.setPreferredSize(new Dimension(0, 245));
        basket.add(cartScroll, BorderLayout.CENTER);

        JPanel basketBottom = Theme.panel(new BorderLayout(0, 12), Theme.WHITE, 0);
        JPanel totalBar = Theme.panel(new BorderLayout(), Theme.PRIMARY_LIGHT, 13);
        totalBar.add(Theme.label("Montant de la vente", 12, true), BorderLayout.WEST);
        totalLabel.setForeground(Theme.PRIMARY);
        totalBar.add(totalLabel, BorderLayout.EAST);
        basketBottom.add(totalBar, BorderLayout.NORTH);
        JPanel actions = Theme.panel(new FlowLayout(FlowLayout.LEFT, 7, 0), Theme.WHITE, 0);
        JButton remove = Theme.button("Retirer", false);
        JButton clear = Theme.button("Vider le panier", false);
        JButton validate = Theme.button("Valider la vente", true);
        remove.addActionListener(e -> removeSelected());
        clear.addActionListener(e -> { cart.clear(); renderCart(); });
        validate.addActionListener(e -> UiErrors.run(this, this::saveSale));
        actions.add(remove); actions.add(clear); actions.add(validate);
        basketBottom.add(actions, BorderLayout.SOUTH);
        basket.add(basketBottom, BorderLayout.SOUTH);

        GridBagConstraints left = new GridBagConstraints();
        left.gridx = 0; left.gridy = 0; left.weightx = 0.40; left.weighty = 1;
        left.fill = GridBagConstraints.BOTH; left.anchor = GridBagConstraints.NORTH;
        left.insets = new Insets(0, 0, 0, 7);
        columns.add(form, left);
        GridBagConstraints right = new GridBagConstraints();
        right.gridx = 1; right.gridy = 0; right.weightx = 0.60; right.weighty = 1;
        right.fill = GridBagConstraints.BOTH; right.anchor = GridBagConstraints.NORTH;
        right.insets = new Insets(0, 7, 0, 0);
        columns.add(basket, right);
        // Ne pas forcer une taille fixe de fenêtre ; garder un scroll en cas de réduction.
        JPanel top = Theme.panel(new BorderLayout(), Theme.BG, 0);
        top.add(columns, BorderLayout.NORTH);
        page.add(scrollPage(top), BorderLayout.CENTER);
        responsiveColumns(page, columns, form, basket, 825, .40);
        return page;
    }

    /** L'historique et le détail côte à côte évitent une grande zone blanche. */
    private JPanel historyTab(){
        JPanel page = Theme.panel(new BorderLayout(), Theme.BG, 6);
        JPanel content = Theme.panel(new BorderLayout(0, 13), Theme.BG, 0);
        JButton refresh = Theme.button("Actualiser l'historique", false);
        refresh.addActionListener(e -> UiErrors.run(this, this::reloadHistory));
        JButton invoice = Theme.button("Exporter la facture PDF", true);
        invoice.addActionListener(e -> exportSelectedInvoice());
        JPanel toolbar = Theme.card(new BorderLayout(10, 0), 13);
        JPanel heading = Theme.panel(new GridLayout(0, 1, 0, 4), Theme.WHITE, 0);
        heading.add(Theme.label("Historique des transactions", 17, true));
        historyCount.setForeground(Theme.MUTED);
        heading.add(historyCount);
        toolbar.add(heading, BorderLayout.WEST);
        JPanel tools = Theme.panel(new FlowLayout(FlowLayout.RIGHT, 7, 0), Theme.WHITE, 0);
        tools.add(invoice); tools.add(refresh);
        toolbar.add(tools, BorderLayout.EAST);
        content.add(toolbar, BorderLayout.NORTH);

        styleTable(historyTable);
        historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        historyTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showDetail();
        });
        detail.setEditable(false);
        detail.setFont(Theme.font(13, false));
        detail.setBackground(Theme.WHITE);
        detail.setForeground(Theme.TEXT);
        detail.setLineWrap(true);
        detail.setWrapStyleWord(true);
        detail.setMargin(new Insets(13, 12, 13, 12));
        detail.setText("Sélectionnez une vente pour voir les détails.");

        JPanel historyCard = Theme.card(new BorderLayout(0, 11), 16);
        historyCard.add(Theme.label("Ventes enregistrées", 15, true), BorderLayout.NORTH);
        JScrollPane historyScroll = Theme.scroll(historyTable);
        historyScroll.setPreferredSize(new Dimension(0, 320));
        historyCard.add(historyScroll, BorderLayout.CENTER);
        JPanel detailsCard = Theme.card(new BorderLayout(0, 11), 16);
        detailsCard.add(Theme.label("Détail de la vente", 15, true), BorderLayout.NORTH);
        JScrollPane detailScroll = new JScrollPane(detail);
        detailScroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        detailScroll.setPreferredSize(new Dimension(0, 320));
        detailsCard.add(detailScroll, BorderLayout.CENTER);
        JPanel split = Theme.panel(new GridBagLayout(), Theme.BG, 0);
        GridBagConstraints l = new GridBagConstraints();
        l.gridx=0; l.gridy=0; l.fill=GridBagConstraints.BOTH; l.weightx=.66; l.weighty=1;
        l.insets=new Insets(0,0,0,7);
        split.add(historyCard,l);
        GridBagConstraints r = new GridBagConstraints();
        r.gridx=1; r.gridy=0; r.fill=GridBagConstraints.BOTH; r.weightx=.34; r.weighty=1;
        r.insets=new Insets(0,7,0,0);
        split.add(detailsCard,r);
        content.add(split,BorderLayout.CENTER);
        JPanel top=Theme.panel(new BorderLayout(),Theme.BG,0);
        top.add(content,BorderLayout.NORTH);
        page.add(scrollPage(top),BorderLayout.CENTER);
        responsiveColumns(page, split, historyCard, detailsCard, 860, .66);
        return page;
    }

    /** En dessous du seuil, disposer les cartes verticalement pour éviter le défilement horizontal. */
    private static void responsiveColumns(JPanel page, JPanel columns, JPanel first,
            JPanel second, int breakpoint, double leftRatio) {
        final boolean[] previous = {false};
        Runnable adjust = () -> {
            boolean stacked = page.getWidth() > 0 && page.getWidth() < breakpoint;
            if (previous[0] == stacked) return;
            previous[0] = stacked;
            GridBagLayout layout = (GridBagLayout)columns.getLayout();
            GridBagConstraints l = new GridBagConstraints();
            l.gridx=0; l.gridy=0; l.weightx=stacked ? 1 : leftRatio;
            l.weighty=0; l.fill=GridBagConstraints.BOTH;
            l.insets=stacked ? new Insets(0,0,10,0) : new Insets(0,0,0,7);
            GridBagConstraints r = new GridBagConstraints();
            r.gridx=stacked ? 0 : 1; r.gridy=stacked ? 1 : 0;
            r.weightx=stacked ? 1 : (1-leftRatio); r.weighty=0;
            r.fill=GridBagConstraints.BOTH;
            r.insets=stacked ? new Insets(0,0,0,0) : new Insets(0,7,0,0);
            layout.setConstraints(first,l);
            layout.setConstraints(second,r);
            columns.revalidate();columns.repaint();
        };
        page.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e){adjust.run();}
        });
    }

    private static JScrollPane scrollPage(JPanel panel) {
        JScrollPane scroll = new JScrollPane(panel,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.BG);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        return scroll;
    }
    private void styleTable(JTable t){
        Theme.table(t);
    }
    private void addToCart(){
        MedicineChoice choice=(MedicineChoice)medicines.getSelectedItem();
        if(choice==null){warn("Aucun médicament disponible.");return;}
        int q=(Integer)quantity.getValue();int already=0;
        for(Sale.Line l:cart)if(l.medicineId==choice.id)already+=l.quantity;
        Medicine current=findMedicine(choice.id);
        if(current==null){warn("Le médicament n'existe plus.");refresh();return;}
        if(q>current.quantity-already){warn("Stock insuffisant. Disponible : "+current.quantity+" ; déjà dans le panier : "+already+".");return;}
        // Une seule ligne par médicament ; la quantité est additionnée.
        for(int i=0;i<cart.size();i++)if(cart.get(i).medicineId==choice.id){
            Sale.Line old=cart.get(i);cart.set(i,new Sale.Line(old.medicineId,current.name,old.quantity+q,current.price));renderCart();return;
        }
        cart.add(new Sale.Line(current.id,current.name,q,current.price));renderCart();
    }
    private Medicine findMedicine(int id){for(Medicine m:MedicineStore.all())if(m.id==id)return m;return null;}
    private void removeSelected(){int r=cartTable.getSelectedRow();if(r<0){warn("Sélectionnez une ligne du panier.");return;}
        cart.remove(cartTable.convertRowIndexToModel(r));renderCart();}
    private void renderCart(){
        cartModel.setRowCount(0);double sum=0;
        for(Sale.Line l:cart){cartModel.addRow(new Object[]{l.medicineId,l.medicineName,l.quantity,money(l.unitPrice),money(l.total())});sum+=l.total();}
        totalLabel.setText("Total : "+money(sum)+" DH");
        int units = 0;
        for (Sale.Line line : cart) units += line.quantity;
        cartCount.setText(cart.isEmpty() ? "Aucun article" : units + (units == 1 ? " unité" : " unités"));
        if (cartScroll != null) {
            int h = Math.min(270, Math.max(145, cartModel.getRowCount() * cartTable.getRowHeight() + 45));
            cartScroll.setPreferredSize(new Dimension(0, Math.min(300, Math.max(195, h))));
            cartScroll.revalidate();
        }
    }
    private void saveSale(){
        ClientChoice client=(ClientChoice)clients.getSelectedItem();
        if(client==null){warn("Sélectionnez un client ou Client de passage.");return;}
        if(cart.isEmpty()){warn("Ajoutez au moins un médicament.");return;}
        if(JOptionPane.showConfirmDialog(this,"Confirmer la vente de "+totalLabel.getText()+" ?","Validation",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        Sale sale;
        try {
            sale = SaleStore.record(client.id, cart);
        } catch (DataError ex) {
            UiErrors.show(this, ex);
            return;
        } catch (IllegalArgumentException ex) {
            warn(ex.getMessage());
            return;
        }
        // Le COMMIT a réussi : ne pas annoncer un échec si l'actualisation échoue ensuite.
        cart.clear();
        renderCart();
        JOptionPane.showMessageDialog(this,"Vente n°"+sale.id+" enregistrée. Montant : "+money(sale.total)+" DH.\nStock mis à jour dans MySQL.","Succès",JOptionPane.INFORMATION_MESSAGE);
        UiErrors.run(this,this::refresh);
    }
    /** Exporter uniquement une vente sélectionnée dans l'historique (déjà enregistrée en base). */
    private void exportSelectedInvoice(){
        int row=historyTable.getSelectedRow();
        if(row<0){warn("Sélectionnez une vente dans l'historique.");return;}
        int id=(Integer)historyModel.getValueAt(historyTable.convertRowIndexToModel(row),0);
        Sale selected=null;
        for(Sale s:historyCache)if(s.id==id){selected=s;break;}
        if(selected==null){warn("Vente introuvable. Actualisez l'historique.");return;}
        JFileChooser chooser=new JFileChooser();
        chooser.setDialogTitle("Exporter la facture en PDF");
        chooser.setFileFilter(new FileNameExtensionFilter("Document PDF (*.pdf)","pdf"));
        chooser.setSelectedFile(new java.io.File(String.format(Locale.ROOT,"Facture_PharmaCare_%06d.pdf",id)));
        if(chooser.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION)return;
        java.io.File file=chooser.getSelectedFile();
        String name=file.getName();
        if(!name.toLowerCase(Locale.ROOT).endsWith(".pdf"))file=new java.io.File(file.getParentFile(),name+".pdf");
        Path target=file.toPath();
        if(java.nio.file.Files.exists(target) && JOptionPane.showConfirmDialog(this,
                "Le fichier existe déjà. Le remplacer ?","Confirmation",JOptionPane.YES_NO_OPTION)
                !=JOptionPane.YES_OPTION)return;
        try{
            FacturePdf.export(selected,target);
            JOptionPane.showMessageDialog(this,"Facture PDF enregistrée :\n"+target.toAbsolutePath(),
                    "Export réussi",JOptionPane.INFORMATION_MESSAGE);
        }catch(IOException|SecurityException|IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this,"Impossible d'exporter la facture : "+ex.getMessage(),
                    "Erreur d'export",JOptionPane.ERROR_MESSAGE);
        }
    }
    private void reloadHistory(){
        List<Sale> data = SaleStore.all();
        historyCache = data;
        historyModel.setRowCount(0);
        for(Sale s:data)historyModel.addRow(new Object[]{s.id,s.date.format(dateFormat),s.clientName,s.lines.size(),money(s.total)});
        if (!data.isEmpty()) historyTable.setRowSelectionInterval(0, 0);
        else detail.setText("Aucune vente enregistrée.");
        historyCount.setText(data.size() + (data.size()==1 ? " vente enregistrée" : " ventes enregistrées"));
    }
    private void showDetail(){int r=historyTable.getSelectedRow();if(r<0)return;
        int id=(Integer)historyModel.getValueAt(historyTable.convertRowIndexToModel(r),0);
        for(Sale s:historyCache)if(s.id==id){
            StringBuilder b=new StringBuilder("Vente n°"+s.id+" — "+s.date.format(dateFormat)+"\nClient : "+s.clientName+"\n\n");
            for(Sale.Line l:s.lines)b.append(l.medicineName).append(" : ").append(l.quantity).append(" × ").append(money(l.unitPrice)).append(" DH = ").append(money(l.total())).append(" DH\n");
            b.append("\nTOTAL : ").append(money(s.total)).append(" DH");detail.setText(b.toString());return;
        }
    }
    @Override public void refresh(){
        if(refreshing)return;refreshing=true;
        try{
            Integer selectedClient=clients.getSelectedItem() instanceof ClientChoice?((ClientChoice)clients.getSelectedItem()).id:null;
            Integer selectedMedicine=medicines.getSelectedItem() instanceof MedicineChoice?((MedicineChoice)medicines.getSelectedItem()).id:null;
            List<Client> clientData = ClientStore.all();
            List<Medicine> medicineData = MedicineStore.all();
            List<Sale> saleData = SaleStore.all();
            clients.removeAllItems();medicines.removeAllItems();
            clients.addItem(new ClientChoice(0,"Client de passage"));
            for(Client c:clientData){clients.addItem(new ClientChoice(c));if(selectedClient!=null&&c.id==selectedClient)clients.setSelectedIndex(clients.getItemCount()-1);}
            for(Medicine m:medicineData){medicines.addItem(new MedicineChoice(m));if(selectedMedicine!=null&&m.id==selectedMedicine)medicines.setSelectedIndex(medicines.getItemCount()-1);}
            historyCache = saleData;
            historyModel.setRowCount(0);
            for(Sale s:saleData)historyModel.addRow(new Object[]{s.id,s.date.format(dateFormat),s.clientName,s.lines.size(),money(s.total)});
            if (!saleData.isEmpty()) historyTable.setRowSelectionInterval(0, 0);
            else detail.setText("Aucune vente enregistrée.");
            historyCount.setText(saleData.size() + (saleData.size()==1 ? " vente enregistrée" : " ventes enregistrées"));
            renderCart();
        }finally{refreshing=false;}
    }
    private static String money(double amount){return String.format(Locale.FRANCE,"%.2f",amount);}
    private void warn(String message){JOptionPane.showMessageDialog(this,message,"Attention",JOptionPane.WARNING_MESSAGE);}
    private static final class ClientChoice{
        final int id;final String name;
        ClientChoice(Client c){id=c.id;name=c.fullName();}
        ClientChoice(int id,String name){this.id=id;this.name=name;}
        @Override public String toString(){return name+" (#"+id+")";}
    }
    private static final class MedicineChoice{
        final int id;final String name;final double price;final int stock;
        MedicineChoice(Medicine m){id=m.id;name=m.name;price=m.price;stock=m.quantity;}
        @Override public String toString(){return name+" — "+money(price)+" DH (stock : "+stock+")";}
    }
}
