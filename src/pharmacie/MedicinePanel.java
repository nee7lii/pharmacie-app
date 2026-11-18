package pharmacie;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;

public class MedicinePanel extends JPanel implements Refreshable {
    private final DefaultTableModel model=new DefaultTableModel(new Object[]{"ID","Nom","Description","Prix (DH)","Quantité","Seuil","État"},0){@Override public boolean isCellEditable(int r,int c){return false;}};
    private final JTable table=new JTable(model);
    private final JTextField search=Theme.field(22);
    public MedicinePanel(){
        setLayout(new BorderLayout(0,18));setBackground(Theme.BG);
        JPanel actions=Theme.panel(new BorderLayout(12,0),Theme.BG,0);
        JPanel left=Theme.panel(new FlowLayout(FlowLayout.LEFT,8,0),Theme.BG,0);
        left.add(Theme.label("Rechercher :",13,true));left.add(search);
        JButton find=Theme.button("Chercher",false);find.addActionListener(e->UiErrors.run(this,this::refresh));left.add(find);actions.add(left,BorderLayout.WEST);
        JPanel buttons=Theme.panel(new FlowLayout(FlowLayout.RIGHT,7,0),Theme.BG,0);
        JButton add=Theme.button("+ Ajouter",true),edit=Theme.button("Modifier",false),delete=Theme.button("Supprimer",false);
        buttons.add(add);buttons.add(edit);buttons.add(delete);actions.add(buttons,BorderLayout.EAST);
        add(actions,BorderLayout.NORTH);
        table.setRowHeight(38);table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);table.setFont(Theme.font(13,false));
        table.getTableHeader().setFont(Theme.font(13,true));table.getTableHeader().setBackground(Theme.PRIMARY_LIGHT);
        table.setGridColor(Theme.LINE);table.setShowVerticalLines(false);
        table.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable t,Object value,boolean selected,boolean focus,int row,int col){
                super.getTableCellRendererComponent(t,value,selected,focus,row,col);setBorder(BorderFactory.createEmptyBorder(0,8,0,8));
                setBackground(selected?Theme.PRIMARY_LIGHT:(row%2==0?Theme.WHITE:Theme.BG));
                setForeground("FAIBLE".equals(t.getValueAt(row,6))?Theme.RED:Theme.TEXT);return this;
            }
        });
        JScrollPane scroll=new JScrollPane(table);scroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));scroll.getViewport().setBackground(Theme.WHITE);
        add(scroll,BorderLayout.CENTER);
        add.addActionListener(e->UiErrors.run(this, () -> editMedicine(null)));
        edit.addActionListener(e->UiErrors.run(this, () -> {Medicine m=selected();if(m!=null)editMedicine(m);}));
        delete.addActionListener(e->UiErrors.run(this, () -> {
            Medicine m=selected();
            if(m!=null && JOptionPane.showConfirmDialog(this,"Supprimer "+m.name+" ?","Confirmation",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
                if(SaleStore.hasMedicine(m.id)||SupplyStore.hasMedicine(m.id)){
                    JOptionPane.showMessageDialog(this,"Ce médicament figure dans une vente ou un approvisionnement : suppression refusée.");return;
                }
                MedicineStore.delete(m.id);refresh();
            }
        }));
        search.addActionListener(e->UiErrors.run(this,this::refresh));refresh();
    }
    private Medicine selected(){int row=table.getSelectedRow();if(row<0){JOptionPane.showMessageDialog(this,"Sélectionnez un médicament.");return null;}
        int id=(Integer)model.getValueAt(table.convertRowIndexToModel(row),0);for(Medicine m:MedicineStore.all())if(m.id==id)return m;return null;
    }
    private void editMedicine(Medicine existing){
        JTextField name=Theme.field(18),description=Theme.field(18),price=Theme.field(18),quantity=Theme.field(18),threshold=Theme.field(18);
        if(existing!=null){name.setText(existing.name);description.setText(existing.description);price.setText(String.valueOf(existing.price));quantity.setText(String.valueOf(existing.quantity));threshold.setText(String.valueOf(existing.threshold));}
        JPanel form=new JPanel(new GridLayout(0,2,8,10));
        String[] labels={"Nom","Description","Prix (DH)","Quantité","Seuil minimal"}; JTextField[] fields={name,description,price,quantity,threshold};
        for(int i=0;i<labels.length;i++){form.add(new JLabel(labels[i]));form.add(fields[i]);}
        while(true){int result=JOptionPane.showConfirmDialog(this,form,existing==null?"Ajouter un médicament":"Modifier le médicament",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);
            if(result!=JOptionPane.OK_OPTION)return;
            try {String n=name.getText().trim(),c=description.getText().trim();double p=Double.parseDouble(price.getText().trim().replace(',','.'));
                int q=Integer.parseInt(quantity.getText().trim()),s=Integer.parseInt(threshold.getText().trim());
                if(n.isEmpty()||n.length()>150||!Double.isFinite(p)||p<0||p>99999999.99||q<0||s<0)throw new IllegalArgumentException();
                if(existing==null)MedicineStore.add(n,c,p,q,s);else MedicineStore.update(existing.id,n,c,p,q,s);
                UiErrors.run(this,this::refresh);return;
            }catch(DataError ex){UiErrors.show(this,ex);}
            catch(IllegalArgumentException ex){JOptionPane.showMessageDialog(this,"Vérifiez les champs : nom obligatoire (150 caractères max), description facultative, prix de 0 à 99 999 999,99 et quantités positives.","Saisie incorrecte",JOptionPane.WARNING_MESSAGE);}
        }
    }
    @Override public void refresh(){
        java.util.List<Medicine> all = MedicineStore.all(); // Lecture d’abord, pas de tableau vidé en cas d’erreur SQL.
        model.setRowCount(0);String q=search.getText().trim().toLowerCase(java.util.Locale.ROOT);
        for(Medicine m:all)if(q.isEmpty()||m.name.toLowerCase(java.util.Locale.ROOT).contains(q)||String.valueOf(m.id).equals(q)){
            model.addRow(new Object[]{m.id,m.name,m.description,String.format(java.util.Locale.FRANCE,"%.2f",m.price),m.quantity,m.threshold,m.quantity<m.threshold?"FAIBLE":"OK"});
        }
    }
}
