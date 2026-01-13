package com.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.automation.utils.WaitUtils;

/**
 * Classe de base pour tous les Page Objects
 */
public class BasePage {
    protected WebDriver driver;
    protected static final Logger logger = LogManager.getLogger(BasePage.class);

    public BasePage(WebDriver driver) {
        this.driver = driver;
    }

    /**
     * Clique sur un élément
     */
    protected void click(By locator) {
        WebElement element = WaitUtils.waitForElementToBeClickable(driver, locator);
        element.click();
        logger.info("Élément cliqué: " + locator);
    }

    /**
     * Entre du texte dans un champ
     */
    protected void sendKeys(By locator, String text) {
        WebElement element = WaitUtils.waitForElementToBeVisible(driver, locator);
        element.clear();
        element.sendKeys(text);
        logger.info("Texte envoyé: " + text + " à " + locator);
    }

    /**
     * Récupère le texte d'un élément
     */
    protected String getText(By locator) {
        WebElement element = WaitUtils.waitForElementToBeVisible(driver, locator);
        String text = element.getText();
        logger.info("Texte récupéré: " + text);
        return text;
    }

    /**
     * Récupère l'attribut d'un élément
     */
    protected String getAttribute(By locator, String attribute) {
        WebElement element = WaitUtils.waitForElementToBeVisible(driver, locator);
        return element.getAttribute(attribute);
    }

    /**
     * Vérifie si un élément est affiché
     */
    protected boolean isElementDisplayed(By locator) {
        try {
            WebElement element = WaitUtils.waitForElementToBeVisible(driver, locator);
            return element.isDisplayed();
        } catch (Exception e) {
            logger.warn("Élément non affiché: " + locator);
            return false;
        }
    }

    /**
     * Navigue vers une URL
     */
    protected void navigateTo(String url) {
        driver.navigate().to(url);
        logger.info("Navigation vers: " + url);
    }

    /**
     * Récupère le titre de la page
     */
    protected String getPageTitle() {
        return driver.getTitle();
    }

    /**
     * Récupère l'URL actuelle
     */
    protected String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /**
     * Actualise la page
     */
    protected void refreshPage() {
        driver.navigate().refresh();
        logger.info("Page actualisée");
    }

    /**
     * Vérifie si au moins un des locateurs est affiché
     */
    protected boolean isAnyElementDisplayed(By... locators) {
        for (By locator : locators) {
            try {
                if (isElementDisplayed(locator)) {
                    return true;
                }
            } catch (Exception e) {
                logger.debug("Élément non trouvé: " + locator);
            }
        }
        return false;
    }
}
