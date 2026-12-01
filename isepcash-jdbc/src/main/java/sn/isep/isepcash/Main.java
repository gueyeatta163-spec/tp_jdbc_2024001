
package sn.isep.isepcash;

import java.io.IOException;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {

        try {
            ConnexionBD bd = ConnexionBD.depuisFichier("db.properties");

            GestionComptes gestion = new GestionComptes(bd);

            // Créer une table vide
            gestion.creerTable();

            // Ajouter les cinq comptes
            System.out.println(gestion.ajouter(
                    new Compte("771234567", "Awa Diop", "STD", 200000)));

            System.out.println(gestion.ajouter(
                    new Compte("781112233", "Moussa Fall", "PRM", 300000)));

            System.out.println(gestion.ajouter(
                    new Compte("701234500", "Fatou Sarr", "MAR", 15000)));

            System.out.println(gestion.ajouter(
new Compte("761010101", "Ibrahima Ndiaye", "STD", 0)));
            System.out.println(gestion.ajouter(
                    new Compte("751112222", "Khady Ba", "PRM", 0)));

            // Tester un numéro déjà utilisé
            System.out.println(gestion.ajouter(
                    new Compte("771234567", "Doublon", "STD", 0)));

        } catch (IOException | SQLException e) {
    System.out.println(e.getClass().getName());
    System.out.println(e.getMessage());
}
    }
}