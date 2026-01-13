# Framework d'Automatisation de Tests Selenium avec Cucumber

Un framework complet pour l'automatisation de tests avec **Selenium WebDriver**, **Cucumber** et **Maven**.

## Caractéristiques

✅ **Page Object Model (POM)** - Architecture moderne et maintenable
✅ **Cucumber BDD** - Tests en langage naturel (Gherkin)
✅ **WebDriverManager** - Gestion automatique des drivers de navigateur
✅ **Logging** - Logs détaillés avec Log4j2
✅ **Configuration externalisée** - Fichier properties pour gérer les paramètres
✅ **Reports Cucumber** - Rapports HTML, JSON et XML
✅ **Attentes intelligentes** - Explicit et Implicit waits
✅ **Multi-navigateur** - Support Chrome et Firefox

## Prérequis

- **Java 11+** installé et configuré
- **Maven 3.6+** installé et configuré
- **Git** (optionnel)

## Structure du projet

```
selenium-automation-project/
├── pom.xml                          # Configuration Maven
├── README.md                         # Ce fichier
├── .gitignore                        # Fichiers à ignorer
└── src/
    └── test/
        ├── java/
        │   └── com/automation/
        │       ├── config/
        │       │   ├── ConfigurationManager.java    # Gestion des propriétés
        │       │   └── DriverFactory.java           # Factory pour WebDriver
        │       ├── pages/
        │       │   ├── BasePage.java                # Classe de base pour POM
        │       │   └── GoogleSearchPage.java        # Exemple de Page Object
        │       ├── stepdefinitions/
        │       │   └── GoogleSearchSteps.java       # Step definitions Cucumber
        │       ├── utils/
        │       │   └── WaitUtils.java               # Utilitaires d'attente
        │       └── runner/
        │           └── RunCucumberTests.java        # Runner Cucumber
        └── resources/
            ├── config.properties                     # Configuration de l'application
            ├── log4j2.properties                     # Configuration des logs
            └── features/
                └── GoogleSearch.feature              # Scénarios de test
```

## Installation

1. **Cloner le repository** (si applicable)
```bash
git clone <repository-url>
cd selenium-automation-project
```

2. **Installer les dépendances Maven**
```bash
mvn clean install
```

## Utilisation

### Exécuter les tests

```bash
# Exécuter tous les tests
mvn test

# Exécuter un test spécifique
mvn test -Dtest=RunCucumberTests
```

### Changer de navigateur

Modifier le fichier `src/test/resources/config.properties` :

```properties
# Pour Chrome
browser=chrome

# Pour Firefox
browser=firefox
```

### Modifier l'URL de base

Éditer `src/test/resources/config.properties` :

```properties
baseUrl=https://votre-site-a-tester.com
```

## Écrire des tests

### 1. Créer une feature Cucumber

Créer un fichier `.feature` dans `src/test/resources/features/` :

```gherkin
# language: fr
Fonctionnalité: Ma nouvelle fonctionnalité

  Scénario: Mon test
    Étant donné ma condition initiale
    Quand j'effectue une action
    Alors je dois voir le résultat attendu
```

### 2. Créer un Page Object

Créer une classe dans `src/test/java/com/automation/pages/` :

```java
public class MyPage extends BasePage {
    private By element = By.id("element-id");
    
    public MyPage(WebDriver driver) {
        super(driver);
    }
    
    public void myAction() {
        click(element);
    }
}
```

### 3. Implémenter les Step Definitions

Créer une classe dans `src/test/java/com/automation/stepdefinitions/` :

```java
@Given("ma condition initiale")
public void given_step() {
    // Implémentation
}

@When("j'effectue une action")
public void when_step() {
    // Implémentation
}

@Then("je dois voir le résultat attendu")
public void then_step() {
    // Implémentation
}
```

## Rapports

Les rapports sont générés après l'exécution des tests dans :

- **HTML Report** : `target/cucumber-reports/cucumber.html`
- **JSON Report** : `target/cucumber-reports/cucumber.json`
- **JUnit XML** : `target/cucumber-reports/cucumber.xml`

## Logs

Les logs sont enregistrés dans :

- **Console** : Affichage en temps réel
- **Fichier** : `logs/automation_test.log`

## Configuration

Les paramètres principaux se trouvent dans `src/test/resources/config.properties` :

| Propriété | Description | Défaut |
|-----------|-------------|--------|
| `browser` | Navigateur à utiliser | chrome |
| `baseUrl` | URL de base de l'application | https://www.google.com |
| `implicitWait` | Timeout implicite (sec) | 10 |
| `explicitWait` | Timeout explicite (sec) | 15 |
| `takeScreenshots` | Capturer les screenshots | true |
| `generateReports` | Générer les rapports | true |

## Meilleures pratiques

1. **Utilisez le Page Object Model** - Maintenabilité et réutilisabilité
2. **Évitez les hard waits** - Préférez les waits explicites
3. **Nommez les éléments clairement** - Facilite la maintenance
4. **Groupez les scénarios similaires** - Par feature ou domaine
5. **Utilisez le logging** - Pour tracer les actions et les erreurs
6. **Nettoyez après les tests** - Fermeture des drivers

## Débogage

### Augmenter le niveau de log

Modifier `src/test/resources/log4j2.properties` :

```properties
rootLogger.level=DEBUG
```

### Exécuter en mode sans interface graphique

Pour Chrome, ajouter dans `DriverFactory.createChromeDriver()` :

```java
options.addArguments("--headless");
```

## Troubleshooting

### Les drivers de navigateur ne sont pas trouvés
```bash
# WebDriverManager devrait les télécharger automatiquement
# Si problème persiste, nettoyez le cache Maven:
mvn clean
```

### Les tests prennent trop de temps
- Réduisez les timeouts dans `config.properties`
- Utilisez le mode headless pour les navigateurs

### Les éléments ne sont pas trouvés
- Augmentez le `explicitWait` dans `config.properties`
- Vérifiez les locateurs avec les DevTools du navigateur

## Ressources

- [Selenium Documentation](https://www.selenium.dev/documentation/)
- [Cucumber Documentation](https://cucumber.io/docs/cucumber/)
- [BDD avec Cucumber](https://cucumber.io/docs/bdd/)

## License

Ce projet est libre d'utilisation.

## Support

Pour toute question ou problème, veuillez consulter la documentation ou créer une issue.

---

**Créé avec ❤️ pour l'automatisation de tests**
