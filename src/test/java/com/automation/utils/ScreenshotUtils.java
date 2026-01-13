package com.automation.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.automation.config.ConfigurationManager;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Utilitaires pour capturer les screenshots
 */
public class ScreenshotUtils {
    private static final Logger logger = LogManager.getLogger(ScreenshotUtils.class);
    private static final String SCREENSHOT_DIR = ConfigurationManager.getProperty("screenshotPath", "screenshots/");

    /**
     * Prend un screenshot et le sauvegarde avec un timestamp
     */
    public static String captureScreenshot(WebDriver driver, String testName) {
        try {
            // Créer le répertoire s'il n'existe pas
            File screenshotDir = new File(SCREENSHOT_DIR);
            if (!screenshotDir.exists()) {
                screenshotDir.mkdirs();
                logger.info("Répertoire de screenshots créé: " + SCREENSHOT_DIR);
            }

            // Générer le nom du fichier avec timestamp
            String timestamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
            String fileName = testName + "_" + timestamp + ".png";
            String filePath = SCREENSHOT_DIR + fileName;

            // Prendre le screenshot
            TakesScreenshot screenshot = (TakesScreenshot) driver;
            File srcFile = screenshot.getScreenshotAs(OutputType.FILE);
            File destFile = new File(filePath);
            FileUtils.copyFile(srcFile, destFile);

            logger.info("Screenshot capturé: " + filePath);
            return filePath;
        } catch (Exception e) {
            logger.error("Erreur lors de la capture du screenshot: " + e.getMessage());
            return null;
        }
    }

    /**
     * Prend un screenshot d'un élément spécifique
     */
    public static String captureElementScreenshot(WebDriver driver, org.openqa.selenium.WebElement element, String elementName) {
        try {
            File screenshotDir = new File(SCREENSHOT_DIR);
            if (!screenshotDir.exists()) {
                screenshotDir.mkdirs();
            }

            String timestamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
            String fileName = elementName + "_" + timestamp + ".png";
            String filePath = SCREENSHOT_DIR + fileName;

            File srcFile = element.getScreenshotAs(OutputType.FILE);
            File destFile = new File(filePath);
            FileUtils.copyFile(srcFile, destFile);

            logger.info("Screenshot d'élément capturé: " + filePath);
            return filePath;
        } catch (Exception e) {
            logger.error("Erreur lors de la capture du screenshot d'élément: " + e.getMessage());
            return null;
        }
    }
}
