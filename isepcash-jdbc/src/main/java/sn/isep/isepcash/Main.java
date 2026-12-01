
package sn.isep.isepcash;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

public class Main {

    public static void main(String[] args) {

        try {
            ConnexionBD bd = ConnexionBD.depuisFichier("db.properties");

            GestionComptes gestion = new GestionComptes(bd);

            gestion.creerTable();

            // Ajouter les cinq comptes
            gestion.ajouter(new Compte("771234567", "Awa Diop", "STD", 200000));
            gestion.ajouter(new Compte("781112233", "Moussa Fall", "PRM", 300000));
            gestion.ajouter(new Compte("701234500", "Fatou Sarr", "MAR", 15000));
            gestion.ajouter(new Compte("761010101", "Ibrahima Ndiaye", "STD", 0));
            gestion.ajouter(new Compte("751112222", "Khady Ba", "PRM", 0));

            // PARTIE 5 : SELECT

            System.out.println("\nTous les comptes :");

            for (Compte c : gestion.lister()) {
                System.out.println(c);
            }

            System.out.println("\nRecherche 781112233 : "
                    + gestion.trouver("781112233"));

            System.out.println("Recherche 700000000 : "
                    + gestion.trouver("700000000"));

            System.out.println("\nComptes STD :");

            for (Compte c : gestion.listerParType("STD")) {
                System.out.println(c);
            }

            System.out.println("\nSolde >= 100000 :");

            for (Compte c : gestion.soldeAuMoins(100000)) {
                System.out.println(c);
            }

            System.out.println("\nStatistiques par type :");

            Map<String, long[]> statistiques =
                    gestion.statistiquesParType();

            for (Map.Entry<String, long[]> entree : statistiques.entrySet()) {

                System.out.println(entree.getKey() + " : "
                        + entree.getValue()[0] + " compte(s), "
                        + entree.getValue()[1] + " FCFA");
            }

            // PARTIE 6 : UPDATE

            System.out.println("\nPARTIE 6 : UPDATE");

            // 1. Déposer 50 000 sur le compte 761010101
            int depot1 = gestion.deposer("761010101", 50000);

            System.out.println("Depot sur 761010101 : "
                    + depot1 + " ligne(s)");

            // 2. Déposer sur un compte inexistant
            int depot2 = gestion.deposer("700000000", 50000);

            System.out.println("Depot sur 700000000 : "
                    + depot2 + " ligne(s)");

            // 3. Changer le titulaire
            int changement = gestion.changerTitulaire(
                    "701234500", "Fatou Sarr Diallo");

            System.out.println("Nouveau titulaire : "
                    + changement + " ligne(s)");

            // 4. Ajouter un bonus de 1000 aux comptes PRM
            int bonus = gestion.bonusParType("PRM", 1000);

            System.out.println("Bonus PRM : "
                    + bonus + " ligne(s)");

            // 5. Afficher tous les comptes après modification
            System.out.println("\nComptes après UPDATE :");

            for (Compte c : gestion.lister()) {
                System.out.println(c);
            }

        } catch (IOException | SQLException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }
}
