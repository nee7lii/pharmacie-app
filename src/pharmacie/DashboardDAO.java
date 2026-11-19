package pharmacie;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Indicateurs du tableau de bord calculés directement dans MySQL. */
public final class DashboardDAO {
    private DashboardDAO() { }

    public static final class Alert {
        public final String medicineName;
        public final int quantity;
        public final int threshold;
        Alert(String name, int quantity, int threshold) {
            this.medicineName = name;
            this.quantity = quantity;
            this.threshold = threshold;
        }
    }

    public static final class Summary {
        public final long medicines, clients, suppliers, sales, lowStock;
        public final BigDecimal turnover;
        public final List<Alert> alerts;
        Summary(long medicines, long clients, long suppliers, long sales, long lowStock,
                BigDecimal turnover, List<Alert> alerts) {
            this.medicines = medicines;
            this.clients = clients;
            this.suppliers = suppliers;
            this.sales = sales;
            this.lowStock = lowStock;
            this.turnover = turnover;
            this.alerts = Collections.unmodifiableList(new ArrayList<>(alerts));
        }
    }

    /** Un même instant de lecture pour les compteurs, plus la liste des alertes. */
    public static Summary load() {
        String counters = "SELECT " +
                "(SELECT COUNT(*) FROM medicament), " +
                "(SELECT COUNT(*) FROM client), " +
                "(SELECT COUNT(*) FROM fournisseur), " +
                "(SELECT COUNT(*) FROM vente), " +
                "(SELECT COUNT(*) FROM medicament WHERE quantite_stock < seuil_minimal), " +
                "(SELECT COALESCE(SUM(montant_total), 0) FROM vente)";
        String warnings = "SELECT nom_medicament, quantite_stock, seuil_minimal " +
                "FROM medicament WHERE quantite_stock < seuil_minimal " +
                "ORDER BY quantite_stock ASC, nom_medicament ASC";
        try (Connection cn = DBConnection.open()) {
            long med, cli, four, ven, low;
            BigDecimal revenue;
            try (PreparedStatement ps = cn.prepareStatement(counters);
                 ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Indicateurs du tableau de bord indisponibles.");
                med = rs.getLong(1);
                cli = rs.getLong(2);
                four = rs.getLong(3);
                ven = rs.getLong(4);
                low = rs.getLong(5);
                revenue = rs.getBigDecimal(6);
            }
            List<Alert> alerts = new ArrayList<>();
            try (PreparedStatement ps = cn.prepareStatement(warnings);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) alerts.add(new Alert(rs.getString(1), rs.getInt(2), rs.getInt(3)));
            }
            return new Summary(med, cli, four, ven, low, revenue, alerts);
        } catch (SQLException ex) {
            throw DataError.sql(ex);
        }
    }
}
