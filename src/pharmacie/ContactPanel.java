package pharmacie;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;

/** Écran commun Clients / Fournisseurs, sans accès direct à SQL. */
public class ContactPanel extends JPanel implements Refreshable {
    private final boolean fournisseurs;
    private final DefaultTableModel model=new DefaultTableModel(new Object[]{"ID","Nom","Téléphone","E-mail","Adresse"},0){
        @Override public boolean isCellEditable(int row,int col){return false;}
    };
    private final JTable table=new JTable(model);
    private final JTextField search=Theme.field(21);

    public ContactPanel(boolean fournisseurs) {
        this.fournisseurs=fournisseurs;
        setLayout(new BorderLayout(0,18)); setBackground(Theme.BG);
        JPanel actions=Theme.panel(new BorderLayout(12,0),Theme.BG,0);
        JPanel left=Theme.panel(new FlowLayout(FlowLayout.LEFT,8,0),Theme.BG,0);
        left.add(Theme.label("Rechercher :",13,true));left.add(search);
        JButton find=Theme.button("Chercher",false);find.addActionListener(e->refresh());left.add(find);
        actions.add(left,BorderLayout.WEST);
        JPanel buttons=Theme.panel(new FlowLayout(FlowLayout.RIGHT,7,0),Theme.BG,0);
        JButton add=Theme.button("+ Ajouter",true),edit=Theme.button("Modifier",false),delete=Theme.button("Supprimer",false);
        buttons.add(add);buttons.add(edit);buttons.add(delete);actions.add(buttons,BorderLayout.EAST);
        add(actions,BorderLayout.NORTH);
        table.setRowHeight(38);table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);table.setFont(Theme.font(13,false));
        table.getTableHeader().setFont(Theme.font(13,true));table.getTableHeader().setBackground(Theme.PRIMARY_LIGHT);
        table.setShowVerticalLines(false);table.setGridColor(Theme.LINE);
        table.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable t,Object value,boolean selected,boolean focus,int row,int col){
                super.getTableCellRendererComponent(t,value,selected,focus,row,col);
                setBorder(BorderFactory.createEmptyBorder(0,10,0,10));
                setBackground(selected?Theme.PRIMARY_LIGHT:(row%2==0?Theme.WHITE:Theme.BG));
                setForeground(Theme.TEXT);return this;
            }
        });
        JScrollPane scroll=new JScrollPane(table);scroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        scroll.getViewport().setBackground(Theme.WHITE);add(scroll,BorderLayout.CENTER);
        JLabel foot=Theme.label("Mode démonstration : les données ne sont pas encore enregistrées dans MySQL.",12,false);
        foot.setForeground(Theme.MUTED);add(foot,BorderLayout.SOUTH);
        add.addActionListener(e->editContact(null));
        edit.addActionListener(e->{Row r=selected();if(r!=null)editContact(r);});
        delete.addActionListener(e->{
            Row r=selected();if(r==null)return;
            if(JOptionPane.showConfirmDialog(this,"Supprimer « "+r.nom+" » ?","Confirmer",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
                if(!fournisseurs && SaleStore.hasClient(r.id)){JOptionPane.showMessageDialog(this,"Ce client figure dans une vente : suppression refusée.");return;}
                if(fournisseurs && SupplyStore.hasSupplier(r.id)){JOptionPane.showMessageDialog(this,"Ce fournisseur figure dans un approvisionnement : suppression refusée.");return;}
                if(fournisseurs)FournisseurStore.delete(r.id);else ClientStore.delete(r.id);
                refresh();
            }
        });
        search.addActionListener(e->refresh());
        refresh();
    }
    private static class Row {
        final int id;final String nom,tel,email,adresse;
        Row(int id,String nom,String tel,String email,String adresse){this.id=id;this.nom=nom;this.tel=tel;this.email=email;this.adresse=adresse;}
    }
    private java.util.List<Row> all(){
        java.util.List<Row> rows=new ArrayList<>();
        if(fournisseurs){for(Fournisseur f:FournisseurStore.all())rows.add(new Row(f.id,f.nom,f.telephone,f.email,f.adresse));}
        else{for(Client c:ClientStore.all())rows.add(new Row(c.id,c.nom,c.telephone,c.email,c.adresse));}
        return rows;
    }
    private Row selected(){
        int index=table.getSelectedRow();
        if(index<0){JOptionPane.showMessageDialog(this,"Sélectionnez une ligne dans le tableau.");return null;}
        int id=(Integer)model.getValueAt(table.convertRowIndexToModel(index),0);
        for(Row r:all())if(r.id==id)return r;
        return null;
    }
    private void editContact(Row existing){
        JTextField nom=Theme.field(20),tel=Theme.field(20),email=Theme.field(20),adresse=Theme.field(20);
        if(existing!=null){nom.setText(existing.nom);tel.setText(existing.tel);email.setText(existing.email);adresse.setText(existing.adresse);}
        JPanel form=new JPanel(new GridLayout(0,2,8,10));
        String[] names={"Nom *","Téléphone","E-mail","Adresse"};JTextField[] fields={nom,tel,email,adresse};
        for(int i=0;i<names.length;i++){form.add(new JLabel(names[i]));form.add(fields[i]);}
        while(true){
            int result=JOptionPane.showConfirmDialog(this,form,existing==null?"Ajouter":"Modifier",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);
            if(result!=JOptionPane.OK_OPTION)return;
            String n=nom.getText().trim(),t=tel.getText().trim(),e=email.getText().trim(),a=adresse.getText().trim();
            if(n.isEmpty()){JOptionPane.showMessageDialog(this,"Le nom est obligatoire.","Saisie incorrecte",JOptionPane.WARNING_MESSAGE);continue;}
            if(!e.isEmpty()&&!e.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")){
                JOptionPane.showMessageDialog(this,"L'adresse e-mail n'est pas valide.","Saisie incorrecte",JOptionPane.WARNING_MESSAGE);continue;
            }
            if(existing==null){if(fournisseurs)FournisseurStore.add(n,t,e,a);else ClientStore.add(n,t,e,a);}
            else{if(fournisseurs)FournisseurStore.update(existing.id,n,t,e,a);else ClientStore.update(existing.id,n,t,e,a);}
            refresh();return;
        }
    }
    @Override public void refresh(){
        model.setRowCount(0);String q=search.getText().trim().toLowerCase(Locale.ROOT);
        for(Row r:all()){
            if(q.isEmpty()||r.nom.toLowerCase(Locale.ROOT).contains(q)||String.valueOf(r.id).equals(q)){
                model.addRow(new Object[]{r.id,r.nom,r.tel,r.email,r.adresse});
            }
        }
    }
}
