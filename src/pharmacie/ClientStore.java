package pharmacie;
import java.sql.*;
import java.util.*;
public final class ClientStore {
    private ClientStore(){}
    private static String[] split(String full){
        String[] values=full.trim().split("\\s+",2);
        return new String[]{values[0],values.length>1?values[1]:""};
    }
    public static List<Client> all(){
        List<Client> list=new ArrayList<>();
        try(Connection cn=DBConnection.open();PreparedStatement ps=cn.prepareStatement("SELECT id_client,nom_client,prenom_client,telephone_client,email_client,adresse_client FROM client ORDER BY id_client");ResultSet rs=ps.executeQuery()){
            while(rs.next())list.add(new Client(rs.getInt(1),(rs.getString(2)+" "+rs.getString(3)).trim(),rs.getString(4),rs.getString(5),rs.getString(6)));
            return list;
        }catch(SQLException ex){throw DataError.sql(ex);}
    }
    public static void add(String nom,String tel,String email,String adresse){write(null,nom,tel,email,adresse);}
    public static void update(int id,String nom,String tel,String email,String adresse){write(id,nom,tel,email,adresse);}
    private static void write(Integer id,String full,String tel,String email,String address){
        String[] names=split(full);
        String sql=id==null?"INSERT INTO client(nom_client,prenom_client,telephone_client,email_client,adresse_client) VALUES(?,?,?,?,?)":"UPDATE client SET nom_client=?,prenom_client=?,telephone_client=?,email_client=?,adresse_client=? WHERE id_client=?";
        try(Connection cn=DBConnection.open();PreparedStatement ps=cn.prepareStatement(sql)){
            ps.setString(1,names[0]);ps.setString(2,names[1]);ps.setString(3,tel);ps.setString(4,email);ps.setString(5,address);if(id!=null)ps.setInt(6,id);ps.executeUpdate();
        }catch(SQLException ex){throw DataError.sql(ex);}
    }
    public static void delete(int id){
        try(Connection cn=DBConnection.open();PreparedStatement ps=cn.prepareStatement("DELETE FROM client WHERE id_client=?")){
            ps.setInt(1,id);ps.executeUpdate();
        }catch(SQLException ex){throw DataError.sql(ex);}
    }
}
