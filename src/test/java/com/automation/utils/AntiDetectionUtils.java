package com.automation.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.Random;

/**
 * Utilitaires pour contourner la détection automatisée
 * Fournit des délais humains et des stratégies pour éviter la détection
 */
public class AntiDetectionUtils {
    private static final Logger logger = LogManager.getLogger(AntiDetectionUtils.class);
    private static final Random random = new Random();
    
    /**
     * Délai humain entre les actions (2-4 secondes)
     */
    public static void humanDelay() {
        int delay = 2000 + random.nextInt(2000); // 2-4 secondes
        try {
            Thread.sleep(delay);
            logger.debug("Délai humain: " + delay + "ms");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("Délai interrompu: " + e.getMessage());
        }
    }
    
    /**
     * Délai court humain entre les mouvements (300-800ms)
     */
    public static void quickHumanDelay() {
        int delay = 300 + random.nextInt(500); // 300-800ms
        try {
            Thread.sleep(delay);
            logger.debug("Délai rapide: " + delay + "ms");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("Délai rapide interrompu: " + e.getMessage());
        }
    }
    
    /**
     * Délai spécifié avec variation aléatoire (+/- 20%)
     */
    public static void randomDelay(int baseDelayMs) {
        int variation = (int) (baseDelayMs * 0.2); // +/- 20%
        int delay = baseDelayMs - variation + random.nextInt(variation * 2);
        try {
            Thread.sleep(delay);
            logger.debug("Délai aléatoire: " + delay + "ms (base: " + baseDelayMs + "ms)");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("Délai aléatoire interrompu: " + e.getMessage());
        }
    }
    
    /**
     * Délai long pour éviter les patterns de bot (5-8 secondes)
     */
    public static void longHumanDelay() {
        int delay = 5000 + random.nextInt(3000); // 5-8 secondes
        try {
            Thread.sleep(delay);
            logger.debug("Délai long: " + delay + "ms");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("Délai long interrompu: " + e.getMessage());
        }
    }
    
    /**
     * Vérifie si le délai passé depuis une action est "humain"
     */
    public static boolean isHumanDelay(long startTimeMs) {
        long elapsed = System.currentTimeMillis() - startTimeMs;
        // Un délai humain est généralement entre 1-10 secondes
        return elapsed >= 1000 && elapsed <= 10000;
    }
    
    /**
     * Génère un délai aléatoire réaliste
     */
    public static int generateRandomDelay(int minMs, int maxMs) {
        return minMs + random.nextInt(maxMs - minMs + 1);
    }
}
