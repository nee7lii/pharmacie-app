package pharmacie;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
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
    private final List<Sale.Line> cart=new ArrayList<>();
    private final JLabel totalLabel=Theme.label("Total : 0,00 DH",19,true);
    private final JTextArea detail=new JTextArea();
    private final DateTimeFormatter dateFormat=DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private List<Sale> historyCache = new ArrayList<>();
    private boolean refreshing=false;
    public SalePanel(){
        setLayout(new BorderLayout());setBackground(Theme.BG);
        JTabbedPane tabs=new JTabbedPane();tabs.setFont(Theme.font(14,true));
        tabs.addTab("Nouvelle vente",newSaleTab());tabs.addTab("Historique des ventes",historyTab());
        add(tabs,BorderLayout.CENTER);refresh();
        tabs.addChangeListener(e->{if(tabs.getSelectedIndex()==1)UiErrors.run(this,this::reloadHistory);});
    }
    private JPanel newSaleTab(){
        JPanel p=Theme.panel(new BorderLayout(0,14),Theme.BG,15);
        JPanel form=Theme.panel(new GridLayout(2,1,0,10),Theme.WHITE,14);
        JPanel top=Theme.panel(new FlowLayout(FlowLayout.LEFT,10,0),Theme.WHITE,0);
        top.add(Theme.label("Client :",13,true));clients.setPreferredSize(new Dimension(250,34));top.add(clients);
        form.add(top);
        JPanel line=Theme.panel(new FlowLayout(FlowLayout.LEFT,10,0),Theme.WHITE,0);
        line.add(Theme.label("Médicament :",13,true));medicines.setPreferredSize(new Dimension(300,34));line.add(medicines);
        line.add(Theme.label("Quantité :",13,true));quantity.setPreferredSize(new Dimension(75,34));line.add(quantity);
        JButton add=Theme.button("+ Ajouter au panier",true);add.addActionListener(e->UiErrors.run(this,this::addToCart));line.add(add);
        form.add(line);p.add(form,BorderLayout.NORTH);
        styleTable(cartTable);
        JScrollPane scroll=new JScrollPane(cartTable);scroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));p.add(scroll,BorderLayout.CENTER);
        JPanel footer=Theme.panel(new BorderLayout(8,8),Theme.WHITE,15);
        JPanel buttons=Theme.panel(new FlowLayout(FlowLayout.LEFT,8,0),Theme.WHITE,0);
        JButton remove=Theme.button("Retirer la ligne",false),clear=Theme.button("Vider le panier",false),validate=Theme.button("Valider la vente",true);
        remove.addActionListener(e->removeSelected());clear.addActionListener(e->{cart.clear();renderCart();});validate.addActionListener(e->UiErrors.run(this,this::saveSale));
        buttons.add(remove);buttons.add(clear);buttons.add(validate);footer.add(buttons,BorderLayout.WEST);
        totalLabel.setForeground(Theme.PRIMARY);footer.add(totalLabel,BorderLayout.EAST);
        p.add(footer,BorderLayout.SOUTH);return p;
    }
    private JPanel historyTab(){
        JPanel p=Theme.panel(new BorderLayout(0,12),Theme.BG,15);
        JButton refresh=Theme.button("Actualiser l'historique",false);refresh.addActionListener(e->UiErrors.run(this,this::reloadHistory));
        JPanel toolbar=Theme.panel(new FlowLayout(FlowLayout.RIGHT),Theme.BG,0);toolbar.add(refresh);p.add(toolbar,BorderLayout.NORTH);
        styleTable(historyTable);
        historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        historyTable.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting())showDetail();});
        JSplitPane split=new JSplitPane(JSplitPane.VERTICAL_SPLIT,new JScrollPane(historyTable),new JScrollPane(detail));
        split.setResizeWeight(0.58);split.setDividerLocation(260);
        detail.setEditable(false);detail.setFont(Theme.font(13,false));detail.setMargin(new Insets(12,12,12,12));
        detail.setText("Sélectionnez une vente pour voir les détails.");
        p.add(split,BorderLayout.CENTER);return p;
    }
    private void styleTable(JTable t){
        t.setRowHeight(36);t.setFont(Theme.font(13,false));t.getTableHeader().setFont(Theme.font(13,true));
        t.getTableHeader().setBackground(Theme.PRIMARY_LIGHT);t.setGridColor(Theme.LINE);t.setShowVerticalLines(false);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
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
    private void reloadHistory(){
        List<Sale> data = SaleStore.all();
        historyCache = data;
        historyModel.setRowCount(0);
        for(Sale s:data)historyModel.addRow(new Object[]{s.id,s.date.format(dateFormat),s.clientName,s.lines.size(),money(s.total)});
        detail.setText("Sélectionnez une vente pour voir les détails.");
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
            detail.setText("Sélectionnez une vente pour voir les détails.");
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
