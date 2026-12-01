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

            // 1. Lister tous les comptes
            System.out.println("\nTous les comptes :");

            for (Compte c : gestion.lister()) {
                System.out.println(c);
            }

            // 2. Trouver un compte
            System.out.println("\nRecherche 781112233 : "
                    + gestion.trouver("781112233"));

            System.out.println("Recherche 700000000 : "
                    + gestion.trouver("700000000"));

            // 3. Lister les comptes STD
            System.out.println("\nComptes STD :");

            for (Compte c : gestion.listerParType("STD")) {
                System.out.println(c);
            }

            // 4. Comptes avec solde au moins 100000
            System.out.println("\nSolde >= 100000 :");

            for (Compte c : gestion.soldeAuMoins(100000)) {
                System.out.println(c);
            }

            // 5. Statistiques par type
            System.out.println("\nStatistiques par type :");

            Map<String, long[]> statistiques =
                    gestion.statistiquesParType();

            for (Map.Entry<String, long[]> entree : statistiques.entrySet()) {

                System.out.println(entree.getKey() + " : "
                        + entree.getValue()[0] + " compte(s), "
                        + entree.getValue()[1] + " FCFA");
            }

        } catch (IOException | SQLException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }
}