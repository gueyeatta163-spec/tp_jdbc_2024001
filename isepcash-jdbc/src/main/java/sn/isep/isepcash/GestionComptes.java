package sn.isep.isepcash;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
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

// Exécuter une requête SQL
private int executer(String sql) throws SQLException {
    try (Connection con = bd.ouvrir();
         Statement st = con.createStatement()) {

        return st.executeUpdate(sql);
    }
}

// PARTIE 3 : CREATE TABLE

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

// Afficher les colonnes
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

// PARTIE 4 : INSERT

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

// PARTIE 5 : SELECT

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

public List<Compte> lister() throws SQLException {

    String sql = "SELECT * FROM compte ORDER BY numero";

    return selectionner(sql);
}

public Compte trouver(String numero) throws SQLException {

    String sql = "SELECT * FROM compte WHERE numero = '" + numero + "'";

    List<Compte> comptes = selectionner(sql);

    if (comptes.isEmpty()) {
        return null;
    }

    return comptes.get(0);
}

public List<Compte> listerParType(String type) throws SQLException {

    String sql = "SELECT * FROM compte WHERE type = '" + type
            + "' ORDER BY solde DESC";

    return selectionner(sql);
}

public List<Compte> soldeAuMoins(long seuil) throws SQLException {

    String sql = "SELECT * FROM compte WHERE solde >= "
            + seuil + " ORDER BY numero";

    return selectionner(sql);
}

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

// BONUS 2 : AFFICHAGE GENERIQUE

public void afficher(String sql) throws SQLException {

    try (Connection con = bd.ouvrir();
         Statement st = con.createStatement();
         ResultSet rs = st.executeQuery(sql)) {

        // Récupérer les informations sur les colonnes
        ResultSetMetaData meta = rs.getMetaData();

        int nombreColonnes = meta.getColumnCount();

        // Afficher les noms des colonnes
        for (int i = 1; i <= nombreColonnes; i++) {
            System.out.print(meta.getColumnName(i) + "\t");
        }

        System.out.println();

        // Afficher les valeurs de chaque ligne
        while (rs.next()) {

            for (int i = 1; i <= nombreColonnes; i++) {

                Object valeur = rs.getObject(i);

                System.out.print(
                        (valeur == null ? "NULL" : valeur) + "\t"
                );
            }

            System.out.println();
        }
    }
}

// PARTIE 6 : UPDATE

public int deposer(String numero, long montant) throws SQLException {

    String sql = "UPDATE compte SET solde = solde + "
            + montant + " WHERE numero = '" + numero + "'";

    return executer(sql);
}

public int changerTitulaire(String numero, String titulaire)
        throws SQLException {

    String sql = "UPDATE compte SET titulaire = '"
            + titulaire + "' WHERE numero = '" + numero + "'";

    return executer(sql);
}

public int bonusParType(String type, long bonus) throws SQLException {

    String sql = "UPDATE compte SET solde = solde + "
            + bonus + " WHERE type = '" + type + "'";

    return executer(sql);
}

// PARTIE 7 : DELETE

public int supprimer(String numero) throws SQLException {

    String sql = "DELETE FROM compte WHERE numero = '" + numero + "'";

    return executer(sql);
}

public int supprimerSoldesNuls() throws SQLException {

    String sql = "DELETE FROM compte WHERE solde = 0";

    return executer(sql);
}

// PARTIE 8 : ALTER TABLE

public void ajouterColonne(String definition) throws SQLException {

    String sql = "ALTER TABLE compte ADD COLUMN " + definition;

    executer(sql);
}

public void modifierColonne(String definition) throws SQLException {

    String sql = "ALTER TABLE compte MODIFY COLUMN " + definition;

    executer(sql);
}

// Syntaxe compatible avec MariaDB 10.4
public void renommerColonne(String ancien, String nouveau)
        throws SQLException {

    String sql = "ALTER TABLE compte CHANGE COLUMN "
            + ancien + " " + nouveau + " VARCHAR(100)";

    executer(sql);
}

public void supprimerColonne(String nom) throws SQLException {

    String sql = "ALTER TABLE compte DROP COLUMN " + nom;

    executer(sql);
}

}