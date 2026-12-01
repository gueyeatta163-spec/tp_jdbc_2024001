
package sn.isep.isepcash;

import java.io.IOException;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {

        try {
            ConnexionBD bd = ConnexionBD.depuisFichier("db.properties");

            GestionComptes gestion = new GestionComptes(bd);

            gestion.creerTable();

            System.out.println("Table compte créée avec succès !");

            System.out.println("Colonnes de la table :");

            for (String colonne : gestion.colonnes()) {
                System.out.println(colonne);
            }

        } catch (IOException | SQLException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }
}
