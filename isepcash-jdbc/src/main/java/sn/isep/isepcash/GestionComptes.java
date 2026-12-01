
package sn.isep.isepcash;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class GestionComptes {

    private ConnexionBD bd;

    public GestionComptes(ConnexionBD bd) {
        this.bd = bd;
    }

    // Exécuter une requête SQL
    private int executer(String sql) throws SQLException {

        try (Connection cx = bd.ouvrir();
             Statement st = cx.createStatement()) {

            return st.executeUpdate(sql);
        }
    }

    // Créer la table compte
    public void creerTable() throws SQLException {

        executer("DROP TABLE IF EXISTS compte");

        String sql = """
            CREATE TABLE compte (
                numero VARCHAR(9) PRIMARY KEY,
                titulaire VARCHAR(80) NOT NULL,
                type CHAR(3) NOT NULL,
                solde BIGINT NOT NULL DEFAULT 0
            )
            """;

        executer(sql);
    }

    // Récupérer les colonnes de la table
    public List<String> colonnes() throws SQLException {

        List<String> resultat = new ArrayList<>();

        String sql = "SHOW COLUMNS FROM compte";

        try (Connection cx = bd.ouvrir();
             Statement st = cx.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                String colonne = rs.getString("Field");
                String type = rs.getString("Type");

                resultat.add(colonne + " " + type);
            }
        }

        return resultat;
    }
}
