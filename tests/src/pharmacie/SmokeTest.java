package pharmacie;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/** Tests sans serveur MySQL : utilitaires et modèles. */
public final class SmokeTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        char[] password = "mot-de-passe-test-2026".toCharArray();
        char[] other = "mauvais-mot-de-passe".toCharArray();
        String hash = PasswordUtil.hash(password);
        check(hash.startsWith("pbkdf2$"), "Format PBKDF2");
        check(PasswordUtil.verify(password, hash), "Authentification correcte");
        check(!PasswordUtil.verify(other, hash), "Rejet d'un mauvais mot de passe");
        check(!PasswordUtil.verify(password, "hash-corrompu"), "Rejet d'un hash invalide");
        Client c = new Client(1, "Alami", "Youssef", "0600000000", "", "Marrakech");
        check(c.fullName().equals("Alami Youssef"), "Nom et prénom séparés");
        Sale.Line one = new Sale.Line(1, "Médicament A", 2, 15.00);
        Sale.Line two = new Sale.Line(2, "Médicament B", 3, 7.50);
        Sale sale = new Sale(1, LocalDateTime.now(), 1, c.fullName(), List.of(one, two));
        check(Math.abs(sale.total - 52.50) < 0.000001, "Total vente multi-médicaments");
        DataError fk = DataError.sql(new SQLException("FK", "23000", 1451));
        check(fk.getMessage().contains("Suppression impossible"), "Message de clé étrangère");
        DataError refused = DataError.sql(new SQLException("denied", "28000", 1045));
        check(refused.getMessage().contains("Accès MySQL refusé"), "Erreur de connexion");
        System.out.println("SmokeTest V6 : OK (PBKDF2, client, vente et erreurs SQL).");
    }
}
