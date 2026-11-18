package pharmacie;
import java.sql.*;
import java.util.*;
/** API historique de la V4 ; désormais chaque opération lit/écrit MySQL via JDBC. */
public final class MedicineStore {
    private MedicineStore(){}
    public static List<Medicine> all(){
        String sql="SELECT id_medicament,nom_medicament,description,prix_vente_actuel,quantite_stock,seuil_minimal FROM medicament ORDER BY id_medicament";
        List<Medicine> list=new ArrayList<>();
        try(Connection cn=DBConnection.open();PreparedStatement ps=cn.prepareStatement(sql);ResultSet rs=ps.executeQuery()){
            while(rs.next())list.add(new Medicine(rs.getInt(1),rs.getString(2),rs.getString(3)==null?"":rs.getString(3),rs.getDouble(4),rs.getInt(5),rs.getInt(6)));
            return list;
        }catch(SQLException ex){throw DataError.sql(ex);}
    }
    public static void add(String name,String description,double price,int quantity,int threshold){
        if(!Double.isFinite(price)||price<0||quantity<0||threshold<0)throw new DataError("Valeurs invalides.");
        String sql="INSERT INTO medicament(nom_medicament,description,prix_vente_actuel,quantite_stock,seuil_minimal) VALUES(?,?,?,?,?)";
        try(Connection cn=DBConnection.open();PreparedStatement ps=cn.prepareStatement(sql)){
            ps.setString(1,name);ps.setString(2,description);ps.setBigDecimal(3,java.math.BigDecimal.valueOf(price));ps.setInt(4,quantity);ps.setInt(5,threshold);ps.executeUpdate();
        }catch(SQLException ex){throw DataError.sql(ex);}
    }
    public static void update(int id,String name,String description,double price,int quantity,int threshold){
        if(!Double.isFinite(price)||price<0||quantity<0||threshold<0)throw new DataError("Valeurs invalides.");
        String sql="UPDATE medicament SET nom_medicament=?,description=?,prix_vente_actuel=?,quantite_stock=?,seuil_minimal=? WHERE id_medicament=?";
        try(Connection cn=DBConnection.open();PreparedStatement ps=cn.prepareStatement(sql)){
            ps.setString(1,name);ps.setString(2,description);ps.setBigDecimal(3,java.math.BigDecimal.valueOf(price));ps.setInt(4,quantity);ps.setInt(5,threshold);ps.setInt(6,id);
            if(ps.executeUpdate()!=1)throw new DataError("Médicament introuvable.");
        }catch(SQLException ex){throw DataError.sql(ex);}
    }
    public static void delete(int id){
        try(Connection cn=DBConnection.open();PreparedStatement ps=cn.prepareStatement("DELETE FROM medicament WHERE id_medicament=?")){
            ps.setInt(1,id);ps.executeUpdate();
        }catch(SQLException ex){throw DataError.sql(ex);}
    }
}
