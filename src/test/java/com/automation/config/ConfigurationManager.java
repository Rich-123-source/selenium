package com.automation.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Gestionnaire de configuration pour lire les propriétés
 */
public class ConfigurationManager {
    private static final Logger logger = LogManager.getLogger(ConfigurationManager.class);
    private static Properties properties;
    private static final String CONFIG_FILE = "src/test/resources/config.properties";

    static {
        try {
            properties = new Properties();
            FileInputStream fileInputStream = new FileInputStream(CONFIG_FILE);
            properties.load(fileInputStream);
            logger.info("Configuration chargée avec succès depuis: " + CONFIG_FILE);
        } catch (IOException e) {
            logger.error("Erreur lors du chargement de la configuration: " + e.getMessage());
            throw new RuntimeException("Impossible de charger le fichier de configuration");
        }
    }

    /**
     * Récupère une propriété par clé
     */
    public static String getProperty(String key) {
        String value = properties.getProperty(key);
        if (value == null) {
            logger.warn("Propriété non trouvée: " + key);
        }
        return value;
    }

    /**
     * Récupère une propriété avec une valeur par défaut
     */
    public static String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    /**
     * Récupère le navigateur configuré
     */
    public static String getBrowser() {
        return getProperty("browser", "chrome");
    }

    /**
     * Récupère l'URL de base
     */
    public static String getBaseUrl() {
        return getProperty("baseUrl", "https://www.google.com");
    }

    /**
     * Récupère le timeout implicite
     */
    public static int getImplicitWait() {
        return Integer.parseInt(getProperty("implicitWait", "10"));
    }

    /**
     * Récupère le timeout explicite
     */
    public static int getExplicitWait() {
        return Integer.parseInt(getProperty("explicitWait", "15"));
    }
}
