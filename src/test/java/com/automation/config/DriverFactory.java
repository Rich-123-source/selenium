package com.automation.config;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Factory pour créer et gérer les instances WebDriver
 */
public class DriverFactory {
    private static final Logger logger = LogManager.getLogger(DriverFactory.class);
    private static ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    /**
     * Crée une instance de WebDriver basée sur le navigateur spécifié
     */
    public static WebDriver createDriver(String browserName) {
        WebDriver driver = null;
        
        switch (browserName.toLowerCase()) {
            case "chrome":
                driver = createChromeDriver();
                break;
            case "firefox":
                driver = createFirefoxDriver();
                break;
            default:
                logger.error("Navigateur non supporté: " + browserName);
                throw new IllegalArgumentException("Navigateur non supporté: " + browserName);
        }
        
        logger.info("WebDriver créé pour: " + browserName);
        return driver;
    }

    /**
     * Crée un driver Chrome avec options
     */
    private static WebDriver createChromeDriver() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        
        // Mode headless pour les tests automatisés
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--window-size=1920,1080");
        
        // Options recommandées pour masquer Selenium
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        options.setExperimentalOption("useAutomationExtension", false);
        
        // User-Agent réaliste pour éviter la détection
        String userAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36";
        options.addArguments("user-agent=" + userAgent);
        
        // Options supplémentaires pour masquer webdriver
        options.addArguments("--disable-extensions");
        options.addArguments("--disable-plugins");
        options.addArguments("--disable-images");
        options.addArguments("--disable-component-extensions-with-background-pages");
        options.addArguments("--disable-default-apps");
        options.addArguments("--enable-automation=false");
        options.addArguments("--disable-web-resources");
        
        // Désactiver les pings et les traceurs
        options.addArguments("--disable-client-side-phishing-detection");
        options.addArguments("--disable-sync");
        options.addArguments("--disable-default-apps");
        
        // Accepter les cookies et éviter les pop-ups
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--disable-prompt-on-repost");
        options.addArguments("--disable-hang-monitor");
        
        // Performance
        options.addArguments("--disable-background-networking");
        options.addArguments("--disable-client-side-phishing-detection");
        options.addArguments("--disable-component-update");
        options.addArguments("--disable-sync");
        
        return new ChromeDriver(options);
    }

    /**
     * Crée un driver Firefox avec options
     */
    private static WebDriver createFirefoxDriver() {
        WebDriverManager.firefoxdriver().setup();
        FirefoxOptions options = new FirefoxOptions();
        options.addArguments("--headless");
        options.addArguments("--window-size=1920,1080");
        options.addPreference("browser.startup.homepage_override.mstone", "ignore");
        options.addPreference("startup.homepage_welcome_url", "");
        options.addPreference("startup.homepage_welcome_url.additional", "");
        options.addPreference("devtools.selfxss.count", 0);
        
        return new FirefoxDriver(options);
    }

    /**
     * Enregistre le driver dans ThreadLocal
     */
    public static void setDriver(WebDriver driver) {
        driverThreadLocal.set(driver);
    }

    /**
     * Récupère le driver depuis ThreadLocal
     */
    public static WebDriver getDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver == null) {
            logger.error("WebDriver n'a pas été initialisé");
            throw new RuntimeException("WebDriver n'a pas été initialisé");
        }
        return driver;
    }

    /**
     * Ferme le driver et le supprime de ThreadLocal
     */
    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            driver.quit();
            driverThreadLocal.remove();
            logger.info("WebDriver fermé");
        }
    }
}
