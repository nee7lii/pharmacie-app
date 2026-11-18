package pharmacie;
import java.sql.*;
import java.util.*;
public final class FournisseurStore {
    private FournisseurStore(){}
    public static List<Fournisseur> all(){
        List<Fournisseur> list=new ArrayList<>();
        try(Connection cn=DBConnection.open();PreparedStatement ps=cn.prepareStatement("SELECT id_fournisseur,nom_fournisseur,telephone_fournisseur,email_fournisseur,adresse_fournisseur FROM fournisseur ORDER BY id_fournisseur");ResultSet rs=ps.executeQuery()){
            while(rs.next())list.add(new Fournisseur(rs.getInt(1),rs.getString(2),rs.getString(3),rs.getString(4),rs.getString(5)));
            return list;
        }catch(SQLException ex){throw DataError.sql(ex);}
    }
    public static void add(String nom,String tel,String email,String adresse){write(null,nom,tel,email,adresse);}
    public static void update(int id,String nom,String tel,String email,String adresse){write(id,nom,tel,email,adresse);}
    private static void write(Integer id,String nom,String tel,String email,String address){
        String sql=id==null?"INSERT INTO fournisseur(nom_fournisseur,telephone_fournisseur,email_fournisseur,adresse_fournisseur) VALUES(?,?,?,?)":"UPDATE fournisseur SET nom_fournisseur=?,telephone_fournisseur=?,email_fournisseur=?,adresse_fournisseur=? WHERE id_fournisseur=?";
        try(Connection cn=DBConnection.open();PreparedStatement ps=cn.prepareStatement(sql)){
            ps.setString(1,nom);ps.setString(2,tel);ps.setString(3,email);ps.setString(4,address);if(id!=null)ps.setInt(5,id);if(ps.executeUpdate()!=1)throw new DataError("Fournisseur introuvable.");
        }catch(SQLException ex){throw DataError.sql(ex);}
    }
    public static void delete(int id){
        try(Connection cn=DBConnection.open();PreparedStatement ps=cn.prepareStatement("DELETE FROM fournisseur WHERE id_fournisseur=?")){
            ps.setInt(1,id);if(ps.executeUpdate()!=1)throw new DataError("Fournisseur introuvable.");
        }catch(SQLException ex){throw DataError.sql(ex);}
    }
}
