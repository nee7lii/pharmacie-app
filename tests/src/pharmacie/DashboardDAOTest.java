package pharmacie;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.sql.*;
import java.util.Properties;
import java.util.logging.Logger;

/** Vérifie les six indicateurs et les alertes sans serveur MySQL. */
public final class DashboardDAOTest {
    private static Object defaultValue(Class<?> type) {
        if (type == boolean.class) return false;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        return null;
    }

    private static ResultSet result(String sql) {
        final boolean counters = sql.contains("COALESCE(SUM(montant_total), 0)");
        final int[] row = {-1};
        return (ResultSet) Proxy.newProxyInstance(DashboardDAOTest.class.getClassLoader(),
                new Class<?>[]{ResultSet.class}, (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "next": return ++row[0] == 0;
                        case "getLong":
                            return new long[]{8, 3, 4, 2, 1}[(Integer) args[0] - 1];
                        case "getBigDecimal": return new BigDecimal("123.45");
                        case "getString": return counters ? null : "Médicament test";
                        case "getInt": return (Integer)args[0] == 2 ? 3 : 10;
                        case "close": return null;
                        default: return defaultValue(method.getReturnType());
                    }
                });
    }

    private static Connection connection() {
        return (Connection) Proxy.newProxyInstance(DashboardDAOTest.class.getClassLoader(),
                new Class<?>[]{Connection.class}, (proxy, method, args) -> {
                    if (method.getName().equals("prepareStatement")) {
                        String sql = (String) args[0];
                        return Proxy.newProxyInstance(DashboardDAOTest.class.getClassLoader(),
                                new Class<?>[]{PreparedStatement.class}, (p, m, a) -> {
                                    if (m.getName().equals("executeQuery")) return result(sql);
                                    return defaultValue(m.getReturnType());
                                });
                    }
                    return defaultValue(method.getReturnType());
                });
    }

    public static void main(String[] args) throws Exception {
        DriverManager.registerDriver(new Driver() {
            @Override public Connection connect(String url, Properties info) { return acceptsURL(url) ? connection() : null; }
            @Override public boolean acceptsURL(String url) { return url.startsWith("jdbc:pharmacare-test:"); }
            @Override public DriverPropertyInfo[] getPropertyInfo(String url, Properties props) { return new DriverPropertyInfo[0]; }
            @Override public int getMajorVersion() { return 1; }
            @Override public int getMinorVersion() { return 0; }
            @Override public boolean jdbcCompliant() { return false; }
            @Override public Logger getParentLogger() { return Logger.getGlobal(); }
        });
        DashboardDAO.Summary s = DashboardDAO.load();
        if (s.medicines != 8 || s.clients != 3 || s.suppliers != 4 || s.sales != 2 || s.lowStock != 1)
            throw new AssertionError("Indicateurs manquants");
        if (s.turnover.compareTo(new BigDecimal("123.45")) != 0)
            throw new AssertionError("Chiffre d'affaires incorrect");
        if (s.alerts.size() != 1 || s.alerts.get(0).quantity != 3 || s.alerts.get(0).threshold != 10)
            throw new AssertionError("Alerte de stock incorrecte");
        System.out.println("DashboardDAOTest V6 : OK (six indicateurs et alertes JDBC simulées).");
    }
}
