package pharmacie;
import java.sql.*;
public final class UserDAO {
    private UserDAO(){}
    public static boolean authenticate(String login,char[] password){
        String sql="SELECT id_utilisateur,login,mot_de_passe_hash,role FROM utilisateur WHERE login=?";
        try(Connection cn=DBConnection.open();PreparedStatement ps=cn.prepareStatement(sql)){
            ps.setString(1,login);
            try(ResultSet rs=ps.executeQuery()){
                if(rs.next() && PasswordUtil.verify(password,rs.getString("mot_de_passe_hash"))){
                    Session.start(rs.getInt("id_utilisateur"),rs.getString("login"),rs.getString("role"));return true;
                }
                return false;
            }
        }catch(SQLException ex){throw DataError.sql(ex);}
    }
}
