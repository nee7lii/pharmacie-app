package pharmacie;

import java.sql.SQLException;

/** Erreur métier ou JDBC présentée de manière compréhensible dans l'interface. */
public class DataError extends IllegalArgumentException {
    public DataError(String message) { super(message); }
    public DataError(String message, Throwable cause) { super(message, cause); }

    public static DataError sql(SQLException ex) {
        int code = ex.getErrorCode();
        String state = ex.getSQLState();
        if (code == 1451) return new DataError(
                "Suppression impossible : cet élément est utilisé dans une vente ou un approvisionnement.", ex);
        if (code == 1452) return new DataError(
                "Référence invalide : vérifiez le client, le fournisseur ou le médicament sélectionné.", ex);
        if (code == 1062) return new DataError("Cette valeur existe déjà dans la base de données.", ex);
        if (code == 1406) return new DataError("Un champ contient trop de caractères.", ex);
        if (code == 3819 || (state != null && state.startsWith("23"))) return new DataError(
                "La valeur saisie ne respecte pas les contraintes de la base de données.", ex);
        if (code == 1045) return new DataError(
                "Accès MySQL refusé. Vérifiez db.user et db.password dans db.properties.", ex);
        if (code == 1049) return new DataError(
                "Base de données 'pharmacie' introuvable. Exécutez sql/pharmacie.sql.", ex);
        if (code == 1213 || code == 1205) return new DataError(
                "La base est occupée. Réessayez l'opération.", ex);
        if (state != null && state.startsWith("08")) return new DataError(
                "Connexion MySQL impossible. Vérifiez que le serveur est démarré.", ex);
        return new DataError("Erreur de base de données : " + ex.getMessage(), ex);
    }
}
