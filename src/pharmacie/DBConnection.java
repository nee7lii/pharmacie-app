package pharmacie;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Ouverture centralisée des connexions JDBC. Ne contient aucun mot de passe. */
public final class DBConnection {
    private DBConnection() {}
    public static Connection open() throws SQLException {
        Properties props = new Properties();
        Path file = Path.of("db.properties");
        if (!Files.isRegularFile(file)) throw new SQLException("Fichier db.properties absent. Copiez db.properties.example et configurez-le.");
        try (InputStream in = Files.newInputStream(file)) { props.load(in); }
        catch (IOException ex) { throw new SQLException("Lecture de db.properties impossible", ex); }
        String url = props.getProperty("db.url", "jdbc:mysql://localhost:3306/pharmacie");
        String user = props.getProperty("db.user", "root");
        String password = props.getProperty("db.password", "");
        if (password.isBlank()) throw new SQLException("Configurez db.password dans db.properties");
        return DriverManager.getConnection(url, user, password);
    }
}
