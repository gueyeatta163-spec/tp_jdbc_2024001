package sn.isep.isepcash;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

public class GestionComptes {

    private ConnexionBD bd;

    public GestionComptes(ConnexionBD bd) {
        this.bd = bd;
    }

    private int executer(String sql) throws SQLException {
        try (Connection con = bd.ouvrir();
             Statement st = con.createStatement()) {

            return st.executeUpdate(sql);
        }
    }

    public void creerTable() throws SQLException {

        executer("DROP TABLE IF EXISTS compte");

        String sql = "CREATE TABLE compte ("
                + "numero VARCHAR(9) PRIMARY KEY, "
                + "titulaire VARCHAR(80) NOT NULL, "
                + "type CHAR(3) NOT NULL, "
                + "solde BIGINT NOT NULL DEFAULT 0"
                + ")";

        executer(sql);

        System.out.println("Table compte créée avec succès !");
    }

    public List<String> colonnes() throws SQLException {

        List<String> resultat = new ArrayList<>();

        try (Connection con = bd.ouvrir();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SHOW COLUMNS FROM compte")) {

            while (rs.next()) {
                resultat.add(rs.getString("Field") + " "
                        + rs.getString("Type"));
            }
        }

        return resultat;
    }

    public boolean ajouter(Compte c) throws SQLException {

        String sql = "INSERT INTO compte (numero, titulaire, type, solde) VALUES ('"
                + c.getNumero() + "', '"
                + c.getTitulaire() + "', '"
                + c.getType() + "', "
                + c.getSolde() + ")";

        try {
            return executer(sql) == 1;

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {
                return false;
            }

            throw e;
        }
    }

    // Méthode privée pour récupérer les comptes
    private List<Compte> selectionner(String sql) throws SQLException {

        List<Compte> comptes = new ArrayList<>();

        try (Connection con = bd.ouvrir();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                Compte c = new Compte(
                        rs.getString("numero"),
                        rs.getString("titulaire"),
                        rs.getString("type"),
                        rs.getLong("solde")
                );

                comptes.add(c);
            }
        }

        return comptes;
    }

    // Lister tous les comptes
    public List<Compte> lister() throws SQLException {

        String sql = "SELECT * FROM compte ORDER BY numero";

        return selectionner(sql);
    }

    // Trouver un compte par son numéro
    public Compte trouver(String numero) throws SQLException {

        String sql = "SELECT * FROM compte WHERE numero = '" + numero + "'";

        List<Compte> comptes = selectionner(sql);

        if (comptes.isEmpty()) {
            return null;
        }

        return comptes.get(0);
    }

    // Lister les comptes par type
    public List<Compte> listerParType(String type) throws SQLException {

        String sql = "SELECT * FROM compte WHERE type = '" + type
                + "' ORDER BY solde DESC";

        return selectionner(sql);
    }

    // Comptes ayant un solde minimum
    public List<Compte> soldeAuMoins(long seuil) throws SQLException {

        String sql = "SELECT * FROM compte WHERE solde >= "
                + seuil + " ORDER BY numero";

        return selectionner(sql);
    }

    // Statistiques par type
    public Map<String, long[]> statistiquesParType() throws SQLException {

        Map<String, long[]> statistiques = new LinkedHashMap<>();

        String sql = "SELECT type, COUNT(*) AS nombre, "
                + "SUM(solde) AS total "
                + "FROM compte GROUP BY type ORDER BY type";

        try (Connection con = bd.ouvrir();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                String type = rs.getString("type");
                long nombre = rs.getLong("nombre");
                long total = rs.getLong("total");

                statistiques.put(type, new long[]{nombre, total});
            }
        }

        return statistiques;
    }
}