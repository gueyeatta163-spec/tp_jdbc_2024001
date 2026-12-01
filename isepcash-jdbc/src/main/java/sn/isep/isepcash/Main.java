package sn.isep.isepcash;

import java.io.IOException;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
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

            int depot1 = gestion.deposer("761010101", 50000);

            System.out.println("Depot sur 761010101 : "
                    + depot1 + " ligne(s)");

            int depot2 = gestion.deposer("700000000", 50000);

            System.out.println("Depot sur 700000000 : "
                    + depot2 + " ligne(s)");

            int changement = gestion.changerTitulaire(
                    "701234500", "Fatou Sarr Diallo");

            System.out.println("Nouveau titulaire : "
                    + changement + " ligne(s)");

            int bonus = gestion.bonusParType("PRM", 1000);

            System.out.println("Bonus PRM : "
                    + bonus + " ligne(s)");

            System.out.println("\nComptes après UPDATE :");

            for (Compte c : gestion.lister()) {
                System.out.println(c);
            }

            // PARTIE 7 : DELETE

            System.out.println("\nPARTIE 7 : DELETE");

            int suppression1 = gestion.supprimer("751112222");

            System.out.println("Suppression 751112222 : "
                    + suppression1 + " ligne(s)");

            int suppression2 = gestion.supprimer("751112222");

            System.out.println("Suppression 751112222 : "
                    + suppression2 + " ligne(s)");

            gestion.deposer("701234500", -15000);

            int suppressionSoldesNuls = gestion.supprimerSoldesNuls();

            System.out.println("Soldes nuls supprimes : "
                    + suppressionSoldesNuls);

            System.out.println("\nComptes après DELETE :");

            for (Compte c : gestion.lister()) {
                System.out.println(c);
            }

            // PARTIE 8 : ALTER TABLE

            System.out.println("\nPARTIE 8 : ALTER TABLE");

            // 1. Ajouter la colonne email
            gestion.ajouterColonne("email VARCHAR(100)");

            // 2. Ajouter la colonne ville
            gestion.ajouterColonne(
                    "ville VARCHAR(40) NOT NULL DEFAULT 'Dakar'");

            // 3. Modifier la taille de titulaire
            gestion.modifierColonne("titulaire VARCHAR(120) NOT NULL");

            // 4. Renommer email en courriel
            gestion.renommerColonne("email", "courriel");

            // 5. Afficher les colonnes
            System.out.println("\nColonnes après ALTER TABLE :");

            for (String colonne : gestion.colonnes()) {
                System.out.println(colonne);
            }

            // 6. Modifier les informations d'Awa Diop
            try (Connection con = bd.ouvrir();
                 Statement st = con.createStatement()) {

                String sql = "UPDATE compte "
                        + "SET courriel = 'awa.diop@isep.sn', "
                        + "ville = 'Thies' "
                        + "WHERE numero = '771234567'";

                st.executeUpdate(sql);
            }

            // Afficher les informations
            System.out.println("\nInformations des comptes :");

            try (Connection con = bd.ouvrir();
                 Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(
                         "SELECT numero, titulaire, ville, courriel "
                         + "FROM compte ORDER BY numero")) {

                while (rs.next()) {

                    System.out.println(
                            rs.getString("numero") + " "
                            + rs.getString("titulaire") + " "
                            + rs.getString("ville") + " "
                            + rs.getString("courriel")
                    );
                }
            }

            // 7. Supprimer la colonne courriel
            gestion.supprimerColonne("courriel");

            System.out.println("\nApres DROP COLUMN :");

            for (String colonne : gestion.colonnes()) {
                System.out.println(colonne);
            }

            System.out.println("\nComptes après DROP COLUMN :");

            for (Compte c : gestion.lister()) {
                System.out.println(c);
            }

        } catch (IOException | SQLException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }
}