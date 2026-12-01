package sn.isep.isepcash;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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
}