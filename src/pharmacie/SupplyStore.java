package pharmacie;
import java.sql.*;
import java.util.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;
/** Une réception est une entête APP + une ligne COMPORTER, extensible à plusieurs lignes. */
public final class SupplyStore {
    private SupplyStore(){}
    public static boolean hasSupplier(int id){return SaleStore.exists("SELECT 1 FROM approvisionnement WHERE id_fournisseur=? LIMIT 1",id);}
    public static boolean hasMedicine(int id){return SaleStore.exists("SELECT 1 FROM comporter WHERE id_medicament=? LIMIT 1",id);}
    public static List<Supply> all(){
        String sql="SELECT a.id_approvisionnement,a.date_approvisionnement,a.id_fournisseur,f.nom_fournisseur,l.id_medicament,m.nom_medicament,l.quantite_recue,m.quantite_stock FROM approvisionnement a JOIN fournisseur f ON f.id_fournisseur=a.id_fournisseur JOIN comporter l ON l.id_approvisionnement=a.id_approvisionnement JOIN medicament m ON m.id_medicament=l.id_medicament ORDER BY a.id_approvisionnement DESC";
        List<Supply> list=new ArrayList<>();
        try(Connection cn=DBConnection.open();PreparedStatement ps=cn.prepareStatement(sql);ResultSet rs=ps.executeQuery()){
            while(rs.next()){
                int qty=rs.getInt(7),stock=rs.getInt(8);
                // Stock après: stock actuel indicatif, pas snapshot historique (MLD ne stocke pas ce snapshot).
                list.add(new Supply(rs.getInt(1),rs.getInt(3),rs.getString(4),rs.getInt(5),rs.getString(6),qty,rs.getTimestamp(2).toLocalDateTime(),Math.max(0,stock-qty),stock));
            }
            return list;
        }catch(SQLException ex){throw DataError.sql(ex);}
    }
    public static Supply receive(int supplierId,int medicineId,int qty,double purchasePrice){
        if(Session.id()<=0)throw new DataError("Connectez-vous avant d'enregistrer un approvisionnement.");
        if(qty<=0||!Double.isFinite(purchasePrice)||purchasePrice<0)throw new DataError("Quantité ou prix d'achat invalide.");
        try(Connection cn=DBConnection.open()){
            cn.setAutoCommit(false);
            try{
                String medicineName;int before;
                try(PreparedStatement ps=cn.prepareStatement("SELECT nom_medicament,quantite_stock FROM medicament WHERE id_medicament=? FOR UPDATE")){
                    ps.setInt(1,medicineId);try(ResultSet rs=ps.executeQuery()){
                        if(!rs.next())throw new DataError("Médicament introuvable.");medicineName=rs.getString(1);before=rs.getInt(2);
                    }
                }
                if ((long) before + qty > Integer.MAX_VALUE)
                    throw new DataError("Cette réception dépasserait la capacité maximale du stock.");
                String supplierName;
                try(PreparedStatement ps=cn.prepareStatement("SELECT nom_fournisseur FROM fournisseur WHERE id_fournisseur=?")){
                    ps.setInt(1,supplierId);try(ResultSet rs=ps.executeQuery()){
                        if(!rs.next())throw new DataError("Fournisseur introuvable.");supplierName=rs.getString(1);
                    }
                }
                int id;
                try(PreparedStatement ps=cn.prepareStatement("INSERT INTO approvisionnement(id_fournisseur,id_utilisateur) VALUES(?,?)",Statement.RETURN_GENERATED_KEYS)){
                    ps.setInt(1,supplierId);ps.setInt(2,Session.id());ps.executeUpdate();
                    try(ResultSet rs=ps.getGeneratedKeys()){if(!rs.next())throw new SQLException("ID approvisionnement manquant");id=rs.getInt(1);}
                }
                try(PreparedStatement ps=cn.prepareStatement("INSERT INTO comporter(id_approvisionnement,id_medicament,quantite_recue,prix_unitaire_achat) VALUES(?,?,?,?)")){
                    ps.setInt(1,id);ps.setInt(2,medicineId);ps.setInt(3,qty);ps.setBigDecimal(4,BigDecimal.valueOf(purchasePrice));ps.executeUpdate();
                }
                try(PreparedStatement ps=cn.prepareStatement("UPDATE medicament SET quantite_stock=quantite_stock+? WHERE id_medicament=?")){
                    ps.setInt(1,qty);ps.setInt(2,medicineId);if(ps.executeUpdate()!=1)throw new DataError("Erreur de mise à jour du stock.");
                }
                cn.commit();return new Supply(id,supplierId,supplierName,medicineId,medicineName,qty,LocalDateTime.now(),before,before + qty);
            }catch(Exception ex){cn.rollback();if(ex instanceof SQLException)throw DataError.sql((SQLException)ex);if(ex instanceof RuntimeException)throw (RuntimeException)ex;throw new DataError(ex.getMessage(),ex);}
            finally{cn.setAutoCommit(true);}
        }catch(SQLException ex){throw DataError.sql(ex);}
    }
}
