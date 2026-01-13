package com.automation.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.automation.config.ConfigurationManager;
import java.time.Duration;

/**
 * Utilitaires pour les waits (attentes) dans Selenium
 */
public class WaitUtils {
    private static final Logger logger = LogManager.getLogger(WaitUtils.class);

    /**
     * Attend qu'un élément soit visible
     */
    public static WebElement waitForElementToBeVisible(WebDriver driver, By locator) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigurationManager.getExplicitWait()));
        logger.info("En attente que l'élément soit visible: " + locator);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Attend qu'un élément soit cliquable
     */
    public static WebElement waitForElementToBeClickable(WebDriver driver, By locator) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigurationManager.getExplicitWait()));
        logger.info("En attente que l'élément soit cliquable: " + locator);
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Attend qu'un élément soit présent
     */
    public static WebElement waitForElementToBePresent(WebDriver driver, By locator) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigurationManager.getExplicitWait()));
        logger.info("En attente que l'élément soit présent: " + locator);
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    /**
     * Attend que le texte soit présent dans un élément
     */
    public static boolean waitForTextToBePresent(WebDriver driver, By locator, String text) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigurationManager.getExplicitWait()));
        logger.info("En attente que le texte soit présent: " + text);
        return wait.until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    /**
     * Attend que le titre contienne un texte
     */
    public static boolean waitForTitleContains(WebDriver driver, String title) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigurationManager.getExplicitWait()));
        logger.info("En attente que le titre contienne: " + title);
        return wait.until(ExpectedConditions.titleContains(title));
    }

    /**
     * Attend que l'URL contienne un texte
     */
    public static boolean waitForUrlContains(WebDriver driver, String url) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigurationManager.getExplicitWait()));
        logger.info("En attente que l'URL contienne: " + url);
        return wait.until(ExpectedConditions.urlContains(url));
    }

    /**
     * Attend qu'un élément soit visible avec un timeout court (pour les vérifications rapides)
     */
    public static WebElement waitForElementToBeVisibleQuick(WebDriver driver, By locator, long timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
        logger.debug("En attente rapide que l'élément soit visible: " + locator + " (timeout: " + timeoutSeconds + "s)");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }
}
