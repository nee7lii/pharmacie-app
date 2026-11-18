package pharmacie;

import java.sql.*;
import java.util.*;

/** DAO des clients, avec nom et prénom distincts. */
public final class ClientStore {
    private ClientStore() { }

    public static List<Client> all() {
        List<Client> list = new ArrayList<>();
        String query = "SELECT id_client,nom_client,prenom_client,telephone_client,email_client,adresse_client FROM client ORDER BY id_client";
        try (Connection cn = DBConnection.open();
             PreparedStatement ps = cn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(new Client(rs.getInt(1), rs.getString(2), rs.getString(3),
                    rs.getString(4), rs.getString(5), rs.getString(6)));
            return list;
        } catch (SQLException ex) { throw DataError.sql(ex); }
    }

    public static void add(String nom, String prenom, String tel, String email, String adresse) {
        write(null, nom, prenom, tel, email, adresse);
    }
    public static void update(int id, String nom, String prenom, String tel, String email, String adresse) {
        write(id, nom, prenom, tel, email, adresse);
    }

    private static void write(Integer id, String nom, String prenom, String tel, String email, String adresse) {
        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank())
            throw new DataError("Le nom et le prénom sont obligatoires.");
        String query = id == null
                ? "INSERT INTO client(nom_client,prenom_client,telephone_client,email_client,adresse_client) VALUES(?,?,?,?,?)"
                : "UPDATE client SET nom_client=?,prenom_client=?,telephone_client=?,email_client=?,adresse_client=? WHERE id_client=?";
        try (Connection cn = DBConnection.open(); PreparedStatement ps = cn.prepareStatement(query)) {
            ps.setString(1, nom.trim()); ps.setString(2, prenom.trim());
            ps.setString(3, tel); ps.setString(4, email); ps.setString(5, adresse);
            if (id != null) ps.setInt(6, id);
            if (ps.executeUpdate() != 1) throw new DataError("Client introuvable.");
        } catch (SQLException ex) { throw DataError.sql(ex); }
    }

    public static void delete(int id) {
        try (Connection cn = DBConnection.open();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM client WHERE id_client=?")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() != 1) throw new DataError("Client introuvable.");
        } catch (SQLException ex) { throw DataError.sql(ex); }
    }
}
