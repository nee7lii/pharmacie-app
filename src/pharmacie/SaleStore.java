package pharmacie;
import java.sql.*;
import java.util.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;
/** Transactions vente + lignes + stock dans une seule transaction atomique. */
public final class SaleStore {
    private SaleStore(){}
    public static List<Sale> all(){
        List<Sale> sales=new ArrayList<>();
        String q="SELECT v.id_vente,v.date_vente,v.id_client,COALESCE(CONCAT(c.nom_client,' ',c.prenom_client),'Client de passage') AS client_name FROM vente v LEFT JOIN client c ON c.id_client=v.id_client ORDER BY v.id_vente DESC";
        try(Connection cn=DBConnection.open();PreparedStatement ps=cn.prepareStatement(q);ResultSet rs=ps.executeQuery()){
            while(rs.next()){
                int id=rs.getInt(1);Timestamp time=rs.getTimestamp(2);int clientId=rs.getInt(3);
                sales.add(new Sale(id,time.toLocalDateTime(),clientId,rs.getString(4),loadLines(cn,id)));
            }
            return sales;
        }catch(SQLException ex){throw DataError.sql(ex);}
    }
    private static List<Sale.Line> loadLines(Connection cn,int id)throws SQLException{
        List<Sale.Line> list=new ArrayList<>();
        String q="SELECT l.id_medicament,m.nom_medicament,l.quantite_vendue,l.prix_unitaire_vente FROM contenir l JOIN medicament m ON m.id_medicament=l.id_medicament WHERE l.id_vente=?";
        try(PreparedStatement ps=cn.prepareStatement(q)){
            ps.setInt(1,id);try(ResultSet rs=ps.executeQuery()){
                while(rs.next())list.add(new Sale.Line(rs.getInt(1),rs.getString(2),rs.getInt(3),rs.getDouble(4)));
            }
        }
        return list;
    }
    public static boolean hasMedicine(int id){return exists("SELECT 1 FROM contenir WHERE id_medicament=? LIMIT 1",id);}
    public static boolean hasClient(int id){return exists("SELECT 1 FROM vente WHERE id_client=? LIMIT 1",id);}
    static boolean exists(String query,int id){
        try(Connection cn=DBConnection.open();PreparedStatement ps=cn.prepareStatement(query)){
            ps.setInt(1,id);try(ResultSet rs=ps.executeQuery()){return rs.next();}
        }catch(SQLException ex){throw DataError.sql(ex);}
    }
    public static Sale record(int clientId,List<Sale.Line> requested){
        if(Session.id()<=0)throw new DataError("Connectez-vous avant d'enregistrer une vente.");
        if(requested==null||requested.isEmpty())throw new DataError("Le panier est vide.");
        Map<Integer,Integer> amounts=new LinkedHashMap<>();
        for(Sale.Line line:requested){
            if(line.quantity<=0)throw new DataError("Quantité invalide.");
            try {
                amounts.merge(line.medicineId,line.quantity,Math::addExact);
            } catch (ArithmeticException ex) {
                throw new DataError("Quantité totale trop élevée.", ex);
            }
        }
        try(Connection cn=DBConnection.open()){
            cn.setAutoCommit(false);
            try{
                if(clientId>0){try(PreparedStatement ps=cn.prepareStatement("SELECT 1 FROM client WHERE id_client=?")){ps.setInt(1,clientId);try(ResultSet rs=ps.executeQuery()){if(!rs.next())throw new DataError("Client introuvable.");}}}
                List<Sale.Line> validated=new ArrayList<>();
                BigDecimal total=BigDecimal.ZERO;
                // Ordre fixe pour limiter les interblocages concurrentiels.
                List<Integer> ids=new ArrayList<>(amounts.keySet());Collections.sort(ids);
                for(int medId:ids){
                    try(PreparedStatement ps=cn.prepareStatement("SELECT nom_medicament,prix_vente_actuel,quantite_stock FROM medicament WHERE id_medicament=? FOR UPDATE")){
                        ps.setInt(1,medId);try(ResultSet rs=ps.executeQuery()){
                            if(!rs.next())throw new DataError("Médicament introuvable (#"+medId+").");
                            String name=rs.getString(1);BigDecimal price=rs.getBigDecimal(2);int stock=rs.getInt(3);int qty=amounts.get(medId);
                            if(stock<qty)throw new DataError("Stock insuffisant pour "+name+" (disponible : "+stock+").");
                            validated.add(new Sale.Line(medId,name,qty,price.doubleValue()));
                            total=total.add(price.multiply(BigDecimal.valueOf(qty)));
                        }
                    }
                }
                int saleId;
                try(PreparedStatement ps=cn.prepareStatement("INSERT INTO vente(montant_total,id_client,id_utilisateur) VALUES(?,?,?)",Statement.RETURN_GENERATED_KEYS)){
                    ps.setBigDecimal(1,total);if(clientId>0)ps.setInt(2,clientId);else ps.setNull(2,Types.INTEGER);ps.setInt(3,Session.id());ps.executeUpdate();
                    try(ResultSet keys=ps.getGeneratedKeys()){if(!keys.next())throw new SQLException("ID vente manquant");saleId=keys.getInt(1);}
                }
                for(Sale.Line line:validated){
                    try(PreparedStatement ps=cn.prepareStatement("INSERT INTO contenir(id_vente,id_medicament,quantite_vendue,prix_unitaire_vente) VALUES(?,?,?,?)")){
                        ps.setInt(1,saleId);ps.setInt(2,line.medicineId);ps.setInt(3,line.quantity);ps.setBigDecimal(4,BigDecimal.valueOf(line.unitPrice));ps.executeUpdate();
                    }
                    try(PreparedStatement ps=cn.prepareStatement("UPDATE medicament SET quantite_stock=quantite_stock-? WHERE id_medicament=? AND quantite_stock>=?")){
                        ps.setInt(1,line.quantity);ps.setInt(2,line.medicineId);ps.setInt(3,line.quantity);
                        if(ps.executeUpdate()!=1)throw new DataError("Stock insuffisant : transaction annulée.");
                    }
                }
                String clientName="Client de passage";
                if(clientId>0)try(PreparedStatement ps=cn.prepareStatement("SELECT CONCAT(nom_client,' ',prenom_client) FROM client WHERE id_client=?")){
                    ps.setInt(1,clientId);try(ResultSet rs=ps.executeQuery()){if(rs.next())clientName=rs.getString(1);}
                }
                cn.commit();return new Sale(saleId,LocalDateTime.now(),clientId,clientName,validated);
            }catch(Exception ex){cn.rollback();if(ex instanceof SQLException)throw DataError.sql((SQLException)ex);if(ex instanceof RuntimeException)throw (RuntimeException)ex;throw new DataError(ex.getMessage(),ex);}
            finally{cn.setAutoCommit(true);}
        }catch(SQLException ex){throw DataError.sql(ex);}
    }
}
