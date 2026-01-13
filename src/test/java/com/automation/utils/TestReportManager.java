package com.automation.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Gestionnaire de rapports de test pour affichage en temps réel
 */
public class TestReportManager {
    private static final Logger logger = LogManager.getLogger(TestReportManager.class);
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private static final String REPORT_FILE = "target/test-report-live.json";
    private static final List<Map<String, Object>> testEvents = Collections.synchronizedList(new ArrayList<>());
    
    static {
        // Créer le fichier de rapport initial
        initializeReport();
    }
    
    /**
     * Initialise le fichier de rapport
     */
    public static void initializeReport() {
        try {
            Files.createDirectories(Paths.get("target"));
            Map<String, Object> report = new HashMap<>();
            report.put("startTime", LocalDateTime.now().toString());
            report.put("events", new ArrayList<>());
            report.put("status", "EN_COURS");
            saveReport(report);
        } catch (IOException e) {
            logger.warn("Impossible de créer le fichier de rapport: " + e.getMessage());
        }
    }
    
    /**
     * Enregistre un événement de test
     */
    public static void logEvent(String eventType, String message, Map<String, Object> data) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS")));
            event.put("type", eventType); // PAGE_LOADED, SEARCH_ENTERED, RESULTS_FOUND, etc.
            event.put("message", message);
            event.put("data", data != null ? data : new HashMap<>());
            
            testEvents.add(event);
            logger.debug("Événement enregistré: " + eventType + " - " + message);
            
            // Mettre à jour le fichier de rapport
            updateReportFile();
        } catch (Exception e) {
            logger.warn("Erreur lors de l'enregistrement de l'événement: " + e.getMessage());
        }
    }
    
    /**
     * Enregistre le chargement d'une page
     */
    public static void logPageLoaded(String url, String title) {
        Map<String, Object> data = new HashMap<>();
        data.put("url", url);
        data.put("title", title);
        logEvent("PAGE_LOADED", "Page chargée: " + title, data);
    }
    
    /**
     * Enregistre l'entrée d'un terme de recherche
     */
    public static void logSearchTerm(String searchTerm) {
        Map<String, Object> data = new HashMap<>();
        data.put("searchTerm", searchTerm);
        logEvent("SEARCH_ENTERED", "Terme de recherche entré: " + searchTerm, data);
    }
    
    /**
     * Enregistre les résultats trouvés
     */
    public static void logResultsFound(int count, String firstResult) {
        Map<String, Object> data = new HashMap<>();
        data.put("resultCount", count);
        data.put("firstResult", firstResult);
        logEvent("RESULTS_FOUND", "Résultats trouvés: " + count + " résultats", data);
    }
    
    /**
     * Enregistre une action de clic
     */
    public static void logClick(String elementDescription, String locator) {
        Map<String, Object> data = new HashMap<>();
        data.put("element", elementDescription);
        data.put("locator", locator);
        logEvent("CLICK", "Clic sur: " + elementDescription, data);
    }
    
    /**
     * Enregistre une attente
     */
    public static void logWait(String description, long durationMs) {
        Map<String, Object> data = new HashMap<>();
        data.put("description", description);
        data.put("durationMs", durationMs);
        logEvent("WAIT", "Attente: " + description + " (" + durationMs + "ms)", data);
    }
    
    /**
     * Enregistre une erreur
     */
    public static void logError(String errorMessage, String errorType) {
        Map<String, Object> data = new HashMap<>();
        data.put("errorMessage", errorMessage);
        data.put("errorType", errorType);
        logEvent("ERROR", "Erreur: " + errorMessage, data);
    }
    
    /**
     * Finalise le rapport de test
     */
    public static void finalizeReport(String status, String message) {
        try {
            Map<String, Object> report = new HashMap<>();
            report.put("startTime", LocalDateTime.now().toString());
            report.put("endTime", LocalDateTime.now().toString());
            report.put("status", status); // SUCCESS ou FAILURE
            report.put("message", message);
            report.put("eventCount", testEvents.size());
            report.put("events", testEvents);
            
            saveReport(report);
            logger.info("Rapport finalisé: " + status);
        } catch (Exception e) {
            logger.warn("Erreur lors de la finalisation du rapport: " + e.getMessage());
        }
    }
    
    /**
     * Met à jour le fichier de rapport avec les événements actuels
     */
    private static void updateReportFile() {
        try {
            Map<String, Object> report = new HashMap<>();
            report.put("lastUpdate", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS")));
            report.put("status", "EN_COURS");
            report.put("eventCount", testEvents.size());
            report.put("events", testEvents);
            
            saveReport(report);
        } catch (Exception e) {
            logger.debug("Erreur lors de la mise à jour du rapport: " + e.getMessage());
        }
    }
    
    /**
     * Sauvegarde le rapport en JSON
     */
    private static void saveReport(Map<String, Object> report) throws IOException {
        Files.write(Paths.get(REPORT_FILE), gson.toJson(report).getBytes());
    }
    
    /**
     * Obtient le rapport actuel
     */
    public static Map<String, Object> getReport() {
        try {
            String content = new String(Files.readAllBytes(Paths.get(REPORT_FILE)));
            return gson.fromJson(content, Map.class);
        } catch (IOException e) {
            logger.warn("Impossible de lire le rapport: " + e.getMessage());
            return new HashMap<>();
        }
    }
    
    /**
     * Efface le rapport
     */
    public static void clearReport() {
        testEvents.clear();
        initializeReport();
    }
}
