package sn.isep.isepcash;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConnexionBD {

    private String url;
    private String utilisateur;
    private String motDePasse;

    public ConnexionBD(String url, String utilisateur, String motDePasse) {
        this.url = url;
        this.utilisateur = utilisateur;
        this.motDePasse = motDePasse;
    }

    public static ConnexionBD depuisFichier(String ressource) throws IOException {

        Properties proprietes = new Properties();

        try (InputStream fichier = ConnexionBD.class.getClassLoader()
                .getResourceAsStream(ressource)) {

            if (fichier == null) {
                throw new IOException("Fichier introuvable : " + ressource);
            }

            proprietes.load(fichier);
        }

        String url = proprietes.getProperty("db.url");
        String utilisateur = proprietes.getProperty("db.user");
        String motDePasse = proprietes.getProperty("db.password");

        return new ConnexionBD(url, utilisateur, motDePasse);
    }

    public Connection ouvrir() throws SQLException {
        return DriverManager.getConnection(url, utilisateur, motDePasse);
    }
}