package pharmacie;
import java.io.Console;
import java.sql.*;
import java.util.Arrays;
/** À exécuter une seule fois pour créer un utilisateur administrateur. */
public final class SetupAdmin {
    public static void main(String[] args){
        Console c=System.console();
        if(c==null){System.err.println("Lancez setup-admin.bat (Windows) ou ./setup-admin.sh (Mac/Linux) depuis un terminal.");return;}
        String login=c.readLine("Login administrateur [admin] : ").trim();
        if(login.isEmpty())login="admin";
        char[] pass=c.readPassword("Mot de passe (minimum 6 caractères) : ");
        if(pass==null||pass.length<6){
            System.err.println("Mot de passe trop court (minimum 6 caractères).");
            if(pass!=null)Arrays.fill(pass,'\0');
            return;
        }
        char[] confirm=c.readPassword("Confirmer le mot de passe : ");
        if(confirm==null||!Arrays.equals(pass,confirm)){
            System.err.println("Mots de passe différents.");
            Arrays.fill(pass,'\0');
            if(confirm!=null)Arrays.fill(confirm,'\0');
            return;
        }
        try(Connection cn=DBConnection.open();PreparedStatement ps=cn.prepareStatement(
                "INSERT INTO utilisateur(nom,prenom,login,mot_de_passe_hash,role) VALUES(?,?,?,?,?)")){
            ps.setString(1,"Administrateur");ps.setString(2,"PharmaCare");ps.setString(3,login);
            ps.setString(4,PasswordUtil.hash(pass));ps.setString(5,"ADMIN");ps.executeUpdate();
            System.out.println("Compte créé. Connectez-vous avec votre mot de passe.");
        }catch(SQLException ex){System.err.println("Erreur : "+ex.getMessage());}
        finally{Arrays.fill(pass,'\0');Arrays.fill(confirm,'\0');}
    }
}
