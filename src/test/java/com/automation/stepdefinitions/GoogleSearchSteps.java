package com.automation.stepdefinitions;

import io.cucumber.java.Before;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.openqa.selenium.WebDriver;
import org.junit.Assert;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.automation.config.DriverFactory;
import com.automation.config.ConfigurationManager;
import com.automation.pages.GoogleSearchPage;
import com.automation.utils.AntiDetectionUtils;
import com.automation.utils.CookieManager;
import com.automation.utils.TestReportManager;

/**
 * Step Definitions pour les scénarios de recherche Google
 */
public class GoogleSearchSteps {
    private static final Logger logger = LogManager.getLogger(GoogleSearchSteps.class);
    private WebDriver driver;
    private GoogleSearchPage googleSearchPage;

    /**
     * Setup - Exécuté avant chaque scénario
     */
    @Before
    public void setUp() {
        logger.info("===== DÉBUT DU SCÉNARIO =====");
        TestReportManager.clearReport();
        
        String browser = ConfigurationManager.getBrowser();
        driver = DriverFactory.createDriver(browser);
        DriverFactory.setDriver(driver);
        
        // Implique wait implicite
        java.time.Duration implicitWait = java.time.Duration.ofSeconds(ConfigurationManager.getImplicitWait());
        driver.manage().timeouts().implicitlyWait(implicitWait);
        
        // Maximise la fenêtre
        driver.manage().window().maximize();
        
        // Charger les cookies sauvegardés pour éviter les captcha
        String baseUrl = ConfigurationManager.getBaseUrl();
        driver.navigate().to(baseUrl);
        AntiDetectionUtils.humanDelay(); // Attendre un peu
        CookieManager.loadCookies(driver, "www.google.com");
        
        // Enregistrer le chargement de la page
        TestReportManager.logPageLoaded(driver.getCurrentUrl(), driver.getTitle());
        
        logger.info("WebDriver configuré avec le navigateur: " + browser);
    }

    /**
     * Teardown - Exécuté après chaque scénario
     */
    @After
    public void tearDown() {
        logger.info("===== FIN DU SCÉNARIO =====");
        
        // Sauvegarder les cookies pour une réutilisation future
        try {
            CookieManager.saveCookies(driver, "www.google.com");
        } catch (Exception e) {
            logger.warn("Impossible de sauvegarder les cookies: " + e.getMessage());
        }
        
        DriverFactory.quitDriver();
    }

    /**
     * Given - L'utilisateur ouvre Google
     */
    @Given("l'utilisateur ouvre la page Google")
    public void user_opens_google() {
        logger.info("Étape: Ouvrir Google");
        String baseUrl = ConfigurationManager.getBaseUrl();
        driver.navigate().to(baseUrl);
        
        // Délai pour éviter la détection lors du chargement initial
        AntiDetectionUtils.humanDelay();
        
        googleSearchPage = new GoogleSearchPage(driver);
        logger.info("Google ouverte");
    }

    /**
     * When - L'utilisateur entre un terme de recherche
     */
    @When("l'utilisateur entre {string} dans la barre de recherche")
    public void user_enters_search_term(String searchTerm) {
        logger.info("Étape: Entrer le terme de recherche: " + searchTerm);
        
        // Enregistrer le terme de recherche
        TestReportManager.logSearchTerm(searchTerm);
        
        // Délai avant d'interagir avec la page (comportement humain)
        AntiDetectionUtils.quickHumanDelay();
        
        googleSearchPage.enterSearchTerm(searchTerm);
        
        // Enregistrer le clic
        TestReportManager.logClick("Barre de recherche", "By.name: q");
        
        // Délai après l'entrée du texte
        AntiDetectionUtils.quickHumanDelay();
    }

    /**
     * When - L'utilisateur clique sur le bouton de recherche
     */
    @When("l'utilisateur appuie sur Entrée")
    public void user_presses_enter() {
        logger.info("Étape: Appuyer sur Entrée");
        
        // Délai avant de soumettre (comportement humain - relire ce qu'on a écrit)
        AntiDetectionUtils.quickHumanDelay();
        
        googleSearchPage.clickSearchButton();
        
        // Attendre plus longtemps pour que les résultats se chargent
        // et pour éviter une interaction trop rapide (pattern de bot)
        AntiDetectionUtils.longHumanDelay();
    }

    /**
     * Then - Vérifier que les résultats de recherche sont affichés
     */
    @Then("les résultats de recherche doivent s'afficher")
    public void search_results_should_be_displayed() {
        logger.info("Étape: Vérifier l'affichage des résultats");
        boolean resultsDisplayed = googleSearchPage.areSearchResultsDisplayed();
        
        if (resultsDisplayed) {
            TestReportManager.logResultsFound(1, "Résultats Google trouvés");
            logger.info("✅ Les résultats de recherche sont bien affichés");
        } else {
            TestReportManager.logError("Résultats non affichés", "ASSERTION_ERROR");
        }
        
        Assert.assertTrue("Les résultats de recherche ne sont pas affichés", resultsDisplayed);
    }

    /**
     * Then - Vérifier que le titre contient le terme de recherche
     */
    @Then("le titre de la page doit contenir {string}")
    public void page_title_should_contain(String expectedText) {
        logger.info("Étape: Vérifier que le titre contient: " + expectedText);
        String pageTitle = googleSearchPage.getSearchPageTitle();
        Assert.assertTrue("Le titre ne contient pas le texte attendu", pageTitle.contains(expectedText));
        logger.info("Titre de la page: " + pageTitle);
    }
}
