package sn.isep.isepcash;

import java.io.IOException;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.Scanner;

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

            gestion.ajouterColonne("email VARCHAR(100)");

            gestion.ajouterColonne(
                    "ville VARCHAR(40) NOT NULL DEFAULT 'Dakar'");

            gestion.modifierColonne("titulaire VARCHAR(120) NOT NULL");

            gestion.renommerColonne("email", "courriel");

            System.out.println("\nColonnes après ALTER TABLE :");

            for (String colonne : gestion.colonnes()) {
                System.out.println(colonne);
            }

            try (Connection con = bd.ouvrir();
                 Statement st = con.createStatement()) {

                String sql = "UPDATE compte "
                        + "SET courriel = 'awa.diop@isep.sn', "
                        + "ville = 'Thies' "
                        + "WHERE numero = '771234567'";

                st.executeUpdate(sql);
            }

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

            gestion.supprimerColonne("courriel");

            System.out.println("\nApres DROP COLUMN :");

            for (String colonne : gestion.colonnes()) {
                System.out.println(colonne);
            }

            System.out.println("\nComptes après DROP COLUMN :");

            for (Compte c : gestion.lister()) {
                System.out.println(c);
            }

            // BONUS 2 : AFFICHAGE GENERIQUE

            System.out.println("\nBONUS 2 : AFFICHAGE GENERIQUE");

            System.out.println("\nTous les comptes :");
            gestion.afficher("SELECT * FROM compte");

            System.out.println("\nComptes de type STD :");

            gestion.afficher(
                    "SELECT numero, titulaire, solde FROM compte WHERE type = 'STD'"
            );

            // BONUS 1 : MENU CONSOLE

            System.out.println("\nBONUS 1 : MENU CONSOLE");

            menu(gestion);

        } catch (IOException | SQLException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    // MENU INTERACTIF

    public static void menu(GestionComptes gestion) throws SQLException {

        Scanner scanner = new Scanner(System.in);
        int choix = 0;

        do {
            System.out.println("\n===== MENU ISEPCASH =====");
            System.out.println("1. Lister les comptes");
            System.out.println("2. Rechercher un compte");
            System.out.println("3. Ajouter un compte");
            System.out.println("4. Déposer de l'argent");
            System.out.println("5. Supprimer un compte");
            System.out.println("6. Quitter");
            System.out.print("Votre choix : ");

            try {
                choix = Integer.parseInt(scanner.nextLine());

                switch (choix) {

                    case 1:
                        System.out.println("\nListe des comptes :");

                        for (Compte c : gestion.lister()) {
                            System.out.println(c);
                        }
                        break;

                    case 2:
                        System.out.print("Numéro du compte : ");
                        String numeroRecherche = scanner.nextLine();

                        Compte compte = gestion.trouver(numeroRecherche);

                        if (compte != null) {
                            System.out.println(compte);
                        } else {
                            System.out.println("Compte introuvable.");
                        }
                        break;

                    case 3:
                        System.out.print("Numéro : ");
                        String numero = scanner.nextLine();

                        System.out.print("Titulaire : ");
                        String titulaire = scanner.nextLine();

                        System.out.print("Type (STD, PRM ou MAR) : ");
                        String type = scanner.nextLine();

                        System.out.print("Solde : ");
                        long solde = Long.parseLong(scanner.nextLine());

                        Compte nouveau = new Compte(
                                numero, titulaire, type, solde
                        );

                        if (gestion.ajouter(nouveau)) {
                            System.out.println("Compte ajouté avec succès.");
                        } else {
                            System.out.println("Impossible d'ajouter le compte.");
                        }
                        break;

                    case 4:
                        System.out.print("Numéro du compte : ");
                        String numeroDepot = scanner.nextLine();

                        System.out.print("Montant à déposer : ");
                        long montant = Long.parseLong(scanner.nextLine());

                        if (montant <= 0) {
                            System.out.println("Le montant doit être positif.");
                        } else {
                            int resultat = gestion.deposer(numeroDepot, montant);

                            System.out.println(
                                    resultat + " ligne(s) modifiée(s)."
                            );
                        }
                        break;

                    case 5:
                        System.out.print("Numéro du compte à supprimer : ");
                        String numeroSuppression = scanner.nextLine();

                        int resultat = gestion.supprimer(numeroSuppression);

                        System.out.println(
                                resultat + " compte(s) supprimé(s)."
                        );
                        break;

                    case 6:
                        System.out.println(
                                "Merci d'avoir utilisé IsepCash !"
                        );
                        break;

                    default:
                        System.out.println("Choix invalide.");
                }

            } catch (NumberFormatException e) {
                System.out.println("Veuillez saisir un nombre valide.");
            }

        } while (choix != 6);
    }
}