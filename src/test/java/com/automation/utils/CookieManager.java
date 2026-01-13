package com.automation.utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.Cookie;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.util.*;

/**
 * Gestionnaire de cookies pour maintenir les sessions et éviter les captcha
 */
public class CookieManager {
    private static final Logger logger = LogManager.getLogger(CookieManager.class);
    private static final String COOKIES_FILE = "src/test/resources/cookies.json";
    private static final Gson gson = new Gson();
    
    /**
     * Accepte les cookies de consentement Google
     */
    public static void acceptGoogleCookies(WebDriver driver) {
        try {
            // Attendre un peu avant de chercher le bouton d'acceptation
            Thread.sleep(500);
            
            // Essayer de cliquer sur le bouton d'acceptation des cookies
            try {
                // XPath pour le bouton "Accepter tout" de Google
                driver.findElement(org.openqa.selenium.By.xpath("//button[contains(., 'Accepter tout')]")).click();
                logger.info("Cookies Google acceptés");
            } catch (Exception e) {
                logger.debug("Bouton 'Accepter tout' non trouvé: " + e.getMessage());
                
                // Essayer le bouton anglais
                try {
                    driver.findElement(org.openqa.selenium.By.xpath("//button[contains(., 'Accept all')]")).click();
                    logger.info("Google cookies accepted (English)");
                } catch (Exception e2) {
                    logger.debug("Button 'Accept all' not found: " + e2.getMessage());
                }
            }
        } catch (InterruptedException e) {
            logger.warn("Acceptation des cookies interrompue: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * Sauvegarde les cookies actuels dans un fichier
     */
    public static void saveCookies(WebDriver driver, String domain) {
        try {
            Set<Cookie> cookies = driver.manage().getCookies();
            List<Map<String, Object>> cookieList = new ArrayList<>();
            
            for (Cookie cookie : cookies) {
                Map<String, Object> cookieMap = new HashMap<>();
                cookieMap.put("name", cookie.getName());
                cookieMap.put("value", cookie.getValue());
                cookieMap.put("domain", cookie.getDomain());
                cookieMap.put("path", cookie.getPath());
                cookieMap.put("expiry", cookie.getExpiry());
                cookieMap.put("secure", cookie.isSecure());
                cookieMap.put("httpOnly", cookie.isHttpOnly());
                cookieList.add(cookieMap);
            }
            
            Files.createDirectories(Paths.get("src/test/resources"));
            Files.write(Paths.get(COOKIES_FILE), gson.toJson(cookieList).getBytes());
            logger.info("Cookies sauvegardés pour le domaine: " + domain);
        } catch (IOException e) {
            logger.warn("Impossible de sauvegarder les cookies: " + e.getMessage());
        }
    }
    
    /**
     * Charge les cookies depuis un fichier
     */
    public static void loadCookies(WebDriver driver, String domain) {
        try {
            if (!Files.exists(Paths.get(COOKIES_FILE))) {
                logger.info("Fichier de cookies non trouvé: " + COOKIES_FILE);
                return;
            }
            
            String content = new String(Files.readAllBytes(Paths.get(COOKIES_FILE)));
            List<Map<String, Object>> cookieList = gson.fromJson(content, 
                new TypeToken<List<Map<String, Object>>>(){}.getType());
            
            for (Map<String, Object> cookieMap : cookieList) {
                try {
                    Cookie cookie = new Cookie(
                        (String) cookieMap.get("name"),
                        (String) cookieMap.get("value"),
                        (String) cookieMap.get("domain"),
                        (String) cookieMap.get("path"),
                        null,
                        (Boolean) cookieMap.get("secure"),
                        (Boolean) cookieMap.get("httpOnly")
                    );
                    driver.manage().addCookie(cookie);
                } catch (Exception e) {
                    logger.debug("Impossible d'ajouter le cookie: " + e.getMessage());
                }
            }
            
            logger.info("Cookies chargés pour le domaine: " + domain);
        } catch (IOException e) {
            logger.warn("Impossible de charger les cookies: " + e.getMessage());
        }
    }
    
    /**
     * Efface tous les cookies
     */
    public static void clearCookies(WebDriver driver) {
        driver.manage().deleteAllCookies();
        logger.info("Tous les cookies supprimés");
    }
    
    /**
     * Affiche les cookies actuels (pour le débogage)
     */
    public static void logCookies(WebDriver driver) {
        Set<Cookie> cookies = driver.manage().getCookies();
        logger.debug("Cookies actuels (" + cookies.size() + "):");
        for (Cookie cookie : cookies) {
            logger.debug("  - " + cookie.getName() + " = " + cookie.getValue());
        }
    }
}
