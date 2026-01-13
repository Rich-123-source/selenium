package com.automation.stepdefinitions;

import io.cucumber.java.Before;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import org.openqa.selenium.WebDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.automation.config.DriverFactory;
import com.automation.config.ConfigurationManager;
import com.automation.utils.ScreenshotUtils;

/**
 * Hooks Cucumber - Exécutés avant et après chaque scénario
 */
public class Hooks {
    private static final Logger logger = LogManager.getLogger(Hooks.class);

    /**
     * Exécuté AVANT chaque scénario
     */
    @Before
    public void beforeScenario(Scenario scenario) {
        logger.info("========================================");
        logger.info("DÉBUT DU SCÉNARIO: " + scenario.getName());
        logger.info("========================================");
    }

    /**
     * Exécuté APRÈS chaque scénario
     */
    @After
    public void afterScenario(Scenario scenario) {
        logger.info("========================================");
        logger.info("FIN DU SCÉNARIO: " + scenario.getName());
        logger.info("Statut: " + scenario.getStatus());
        logger.info("========================================");

        // Prendre un screenshot en cas d'échec
        if (scenario.isFailed()) {
            logger.error("⚠️  SCÉNARIO ÉCHOUÉ - Capture du screenshot");
            try {
                WebDriver driver = DriverFactory.getDriver();
                if (driver != null) {
                    String screenshotPath = ScreenshotUtils.captureScreenshot(
                        driver,
                        scenario.getName()
                    );
                    logger.error("Screenshot sauvegardé: " + screenshotPath);
                }
            } catch (Exception e) {
                logger.error("Impossible de capturer le screenshot: " + e.getMessage());
            }
        } else {
            logger.info("✅ SCÉNARIO RÉUSSI");
        }

        // Fermer le driver
        try {
            DriverFactory.quitDriver();
        } catch (Exception e) {
            logger.warn("Impossible de fermer le driver: " + e.getMessage());
        }
    }
}
