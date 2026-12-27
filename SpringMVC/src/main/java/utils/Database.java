package utils;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

//? OUVRE LES CONNEXIONS A LA BASE | reglages dans resources/database.properties
public class Database {
    private static Properties config;

    //! UNE NOUVELLE CONNEXION PAR APPEL | a fermer avec try-with-resources
    public static Connection getConnection() throws SQLException {
        Properties config = getConfig();
        return DriverManager.getConnection(
                config.getProperty("db.url"),
                config.getProperty("db.user"),
                config.getProperty("db.password"));
    }

    // lu au premier appel seulement, l'application demarre donc meme sans base
    private static synchronized Properties getConfig() throws SQLException {
        if (config != null) {
            return config;
        }

        try (InputStream file = Database.class.getResourceAsStream("/database.properties")) {
            if (file == null) {
                throw new SQLException("database.properties introuvable (copier database.properties.example)");
            }
            Properties loaded = new Properties();
            loaded.load(file);
            //! OBLIGATOIRE DANS TOMCAT | sinon "No suitable driver"
            Class.forName(loaded.getProperty("db.driver"));
            config = loaded;
            return config;
        } catch (IOException | ClassNotFoundException e) {
            throw new SQLException("Configuration de la base invalide", e);
        }
    }
}
