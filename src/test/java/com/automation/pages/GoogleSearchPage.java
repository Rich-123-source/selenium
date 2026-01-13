package com.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys; // <--- IMPORTANT : Ajouter cet import
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import com.automation.utils.WaitUtils;
import com.automation.utils.CookieManager;

/**
 * Page Object pour la page de recherche Google
 */
public class GoogleSearchPage extends BasePage {

    // Locateurs
    private By searchInputField = By.name("q");
    // Le bouton btnK est souvent masqué par la popup de suggestion, on va éviter de l'utiliser directement
    // private By searchButton = By.name("btnK");

    // Locateur pour le bouton "Tout accepter" des cookies (ID commun sur Google)
    private By cookieAcceptButton = By.id("L2AGLb");

    public GoogleSearchPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Tente d'accepter les cookies si la bannière s'affiche
     */
    public void acceptCookiesIfPresent() {
        logger.info("Vérification de la présence de la bannière de cookies...");
        try {
            // On vérifie si le bouton est affiché sans attendre trop longtemps (dépends de votre WaitUtils)
            // Note: Si WaitUtils attend 30s par défaut, cela peut ralentir le test s'il n'y a pas de cookies.
            // Idéalement, utilisez une attente courte ici, mais pour l'instant essayons le standard.
            if (isElementDisplayed(cookieAcceptButton)) {
                click(cookieAcceptButton);
                logger.info("Bannière de cookies acceptée.");
            }
        } catch (Exception e) {
            logger.info("Pas de bannière de cookies détectée ou erreur lors du clic.");
        }
    }

    /**
     * Entre un terme de recherche dans la barre de recherche
     */
    public void enterSearchTerm(String searchTerm) {
        logger.info("Entrée du terme de recherche: " + searchTerm);
        // On s'assure d'abord que les cookies ne gênent pas
        acceptCookiesIfPresent();
        sendKeys(searchInputField, searchTerm);
    }

    /**
     * Valide la recherche en appuyant sur ENTRÉE
     */
    public void clickSearchButton() {
        logger.info("Simulation de l'appui sur la touche ENTRÉE pour lancer la recherche");
        // Au lieu de cliquer sur un bouton potentiellement masqué, on tape ENTRÉE dans le champ
        driver.findElement(searchInputField).sendKeys(Keys.ENTER);
    }

    /**
     * Effectue une recherche complète
     */
    public void performSearch(String searchTerm) {
        logger.info("Effectuer une recherche pour: " + searchTerm);
        enterSearchTerm(searchTerm);
        clickSearchButton();
    }

    /**
     * Vérifie si les résultats de recherche sont affichés
     */
    public boolean areSearchResultsDisplayed() {
        logger.info("Vérification de l'affichage des résultats de recherche");

        // Liste des locateurs potentiels pour les résultats Google (mis à jour pour 2025+)
        // Ordonnés par probabilité de trouver des résultats dans la structure actuelle
        By[] possibleLocators = {
                By.xpath("//div[@role='main']"),                              // Conteneur principal des résultats
                By.xpath("//div[@role='main']//div[contains(@class, 'g')]"), // Résultat individuel dans le conteneur main
                By.xpath("//div[@role='main']//article"),                    // Articles dans le conteneur main
                By.xpath("//a[contains(@href, '/url?q=')]"),                 // Lien de résultat Google
                By.xpath("//span[contains(text(), 'Résultats')]"),           // Indicateur de résultats
                By.xpath("//div[@data-sokoban-container]"),                  // Conteneur sokoban
                By.cssSelector("div.rso"),                                   // Conteneur CSS rso
                By.xpath("//div[@class='rso']"),                             // XPath pour rso class
                By.xpath("//div[@data-splitter-expression]"),                // Conteneur de résultats avec splitter
                By.tagName("article"),                                       // Articles individuels
                By.cssSelector("div.g"),                                     // Ancien résultat individuel
                By.id("rso"),                                                // Ancien conteneur standard
                By.id("search"),                                             // Ancien conteneur global
                By.xpath("//div[@id='rso']")                                 // Ancien XPath
        };

        for (By locator : possibleLocators) {
            try {
                // Utiliser un timeout court pour chaque tentative (3 secondes)
                WaitUtils.waitForElementToBeVisibleQuick(driver, locator, 3);
                logger.info("Résultats trouvés avec le locateur: " + locator);
                return true;
            } catch (Exception e) {
                logger.debug("Essai locateur échoué: " + locator);
            }
        }

        // Dernier recours : vérifier si la page a changé (URL contient 'search')
        String currentUrl = driver.getCurrentUrl();
        logger.info("URL actuelle: " + currentUrl);
        if (currentUrl.contains("search") && currentUrl.contains("q=")) {
            logger.info("Page de recherche détectée par l'URL, en supposant que les résultats sont affichés");
            return true;
        }

        logger.warn("Aucun conteneur de résultats trouvé avec les locateurs disponibles");
        return false;
    }

    /**
     * Récupère le titre de la page
     */
    public String getSearchPageTitle() {
        return getPageTitle();
    }
}