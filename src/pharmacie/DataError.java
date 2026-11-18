package pharmacie;
import java.sql.SQLException;
/** Erreur fonctionnelle affichable dans l'interface. */
public class DataError extends IllegalArgumentException {
    public DataError(String message){super(message);}
    public DataError(String message, Throwable cause){super(message,cause);}
    public static DataError sql(SQLException ex){
        if (ex.getErrorCode()==1451 || ex.getErrorCode()==1452)
            return new DataError("Opération refusée : cet élément est lié à d'autres enregistrements.",ex);
        if(ex.getErrorCode()==1062)return new DataError("Cette valeur existe déjà dans la base.",ex);
        return new DataError("Erreur MySQL : "+ex.getMessage(),ex);
    }
}
