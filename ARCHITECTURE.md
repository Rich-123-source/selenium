# Architecture du Framework de Test Selenium

## Vue d'ensemble

Ce framework suit une architecture en couches utilisant le **Page Object Model (POM)** et **Behavior Driven Development (BDD)** avec Cucumber.

```
┌─────────────────────────────────────────┐
│     LAYER 1: Scénarios (Cucumber)       │
│     Fichiers .feature en langage naturel │
└────────────────┬────────────────────────┘
                 │
┌────────────────▼────────────────────────┐
│   LAYER 2: Step Definitions             │
│   Mappe les étapes Gherkin à du code   │
└────────────────┬────────────────────────┘
                 │
┌────────────────▼────────────────────────┐
│   LAYER 3: Page Objects                 │
│   Encapsule la logique des pages        │
└────────────────┬────────────────────────┘
                 │
┌────────────────▼────────────────────────┐
│   LAYER 4: Utils & Config               │
│   Waits, Screenshots, Configuration     │
└────────────────┬────────────────────────┘
                 │
┌────────────────▼────────────────────────┐
│   LAYER 5: WebDriver Factory            │
│   Gère les instances du navigateur      │
└──────────────────────────────────────────┘
```

## Composants principaux

### 1. **DriverFactory** (`config/DriverFactory.java`)
- Crée et gère les instances de WebDriver
- Utilise ThreadLocal pour la gestion multi-thread
- Supporte Chrome et Firefox
- Utilise WebDriverManager pour l'auto-téléchargement des drivers

```java
// Utilisation
WebDriver driver = DriverFactory.createDriver("chrome");
DriverFactory.setDriver(driver);
// ...
DriverFactory.quitDriver();
```

### 2. **ConfigurationManager** (`config/ConfigurationManager.java`)
- Charge les propriétés depuis `config.properties`
- Fournit les valeurs par défaut
- Centralize la configuration

```java
String browser = ConfigurationManager.getBrowser();
String baseUrl = ConfigurationManager.getBaseUrl();
int waitTime = ConfigurationManager.getExplicitWait();
```

### 3. **BasePage** (`pages/BasePage.java`)
- Classe parent pour tous les Page Objects
- Encapsule les interactions Selenium
- Applique automatiquement les waits explicites
- Fournit des méthodes réutilisables

```java
protected void click(By locator)
protected void sendKeys(By locator, String text)
protected String getText(By locator)
protected boolean isElementDisplayed(By locator)
```

### 4. **Page Objects** (`pages/*.java`)
- Représentent une page ou une section de l'application
- Héritent de BasePage
- Définissent les locateurs
- Implémentent les actions métier

```java
public class GoogleSearchPage extends BasePage {
    private By searchInput = By.name("q");
    
    public void performSearch(String query) {
        sendKeys(searchInput, query);
    }
}
```

### 5. **Step Definitions** (`stepdefinitions/*.java`)
- Implémentent les étapes Gherkin
- Utilisent les Page Objects
- Réalisent les assertions

```java
@Given("l'utilisateur ouvre Google")
public void user_opens_google() {
    driver.navigate().to("https://google.com");
    googlePage = new GoogleSearchPage(driver);
}
```

### 6. **Hooks** (`stepdefinitions/Hooks.java`)
- Exécutés avant et après chaque scénario
- Initialisent et ferment le driver
- Capturent les screenshots en cas d'erreur

### 7. **Utils**
- **WaitUtils**: Gère les attentes explicites
- **ScreenshotUtils**: Capture et sauvegarde les screenshots

### 8. **Features** (`resources/features/*.feature`)
- Scénarios en langage Gherkin
- Utilise le format BDD
- Indépendant de l'implémentation technique

## Flux d'exécution

```
1. Runner Cucumber démarre
   ↓
2. Cucumber lit les fichiers .feature
   ↓
3. Pour chaque scénario:
   ├─ Exécute @Before (setUp)
   ├─ Mappe chaque étape à une Step Definition
   ├─ Chaque Step utilise un Page Object
   ├─ Le Page Object utilise BasePage et WaitUtils
   ├─ Exécute @After (tearDown + screenshot si erreur)
   ↓
4. Génère les rapports (HTML, JSON, XML)
```

## Patterns utilisés

### 1. **Page Object Model (POM)**
Encapsule la logique d'une page dans une classe dédiée.

**Avantages:**
- Maintenance facile
- Réutilisabilité
- Isolation des changements UI
- Meilleure lisibilité

### 2. **Factory Pattern**
Crée les instances de WebDriver de manière centralisée.

### 3. **Singleton (Configuration)**
ConfigurationManager est un singleton implicite (classe statique).

### 4. **ThreadLocal**
DriverFactory utilise ThreadLocal pour supporter les tests parallèles.

## Configuration

### `config.properties`
```properties
browser=chrome                 # Navigateur
baseUrl=https://google.com    # URL de base
implicitWait=10               # Timeout implicite
explicitWait=15               # Timeout explicite
screenshotPath=screenshots/   # Dossier des screenshots
```

### `log4j2.properties`
Configuré pour enregistrer les logs dans:
- **Console**: Affichage en temps réel
- **Fichier**: `logs/automation_test.log`

## Extension du framework

### Ajouter un nouveau test

1. **Créer une feature** → `src/test/resources/features/MyFeature.feature`
2. **Créer un Page Object** → `src/test/java/com/automation/pages/MyPage.java`
3. **Créer les Steps** → `src/test/java/com/automation/stepdefinitions/MySteps.java`
4. **Exécuter** → `mvn test`

### Ajouter un nouveau navigateur

Dans `DriverFactory.createDriver()`:
```java
case "edge":
    driver = createEdgeDriver();
    break;
```

### Ajouter des waits supplémentaires

Dans `WaitUtils`:
```java
public static void waitForCondition(WebDriver driver, Condition condition) {
    // Implémentation
}
```

## Bonnes pratiques

### ✅ À faire

```java
// ✅ Bon: Utilise les waits explicites
protected void click(By locator) {
    WebElement element = WaitUtils.waitForElementToBeClickable(driver, locator);
    element.click();
}

// ✅ Bon: Locateurs en constantes
private By searchButton = By.id("search-btn");

// ✅ Bon: Noms descriptifs
public void submitLoginForm(String username, String password)

// ✅ Bon: Steps réutilisables
@Given("l'utilisateur est connecté")
public void user_is_logged_in()
```

### ❌ À éviter

```java
// ❌ Mauvais: Sleep dur
Thread.sleep(5000);

// ❌ Mauvais: Locateurs en dur dans les steps
driver.findElement(By.xpath("//div[@id='xyz']")).click();

// ❌ Mauvais: Steps trop complexes
@When("je fais plusieurs actions")
public void i_do_many_things() {
    // 20 lignes de code...
}

// ❌ Mauvais: Pas d'encapsulation
WebElement element = driver.findElement(By.id("element"));
element.click();
element.sendKeys("text");
```

## Débogage

### Augmenter le niveau de log
```properties
# log4j2.properties
rootLogger.level=DEBUG
```

### Mode headless
```java
// Dans DriverFactory
options.addArguments("--headless");
```

### Afficher les locateurs trouvés
```java
// Dans WaitUtils
logger.info("En attente de: " + locator);
```

## Performance

### Optimisations possibles

1. **Réduire les timeouts** si les éléments sont stables
2. **Utiliser le mode headless** pour plus de rapidité
3. **Paralléliser les tests** avec Maven Surefire
4. **Utiliser des fixtures** pour initialiser les données

### Exemple parallélisation
```xml
<!-- pom.xml -->
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-surefire-plugin</artifactId>
    <configuration>
        <parallel>methods</parallel>
        <threadCount>4</threadCount>
    </configuration>
</plugin>
```

## Ressources

- [Page Object Model - Selenium](https://www.selenium.dev/documentation/test_practices/encouraged/page_object_models/)
- [BDD avec Cucumber](https://cucumber.io/docs/bdd/)
- [Gherkin Syntax](https://cucumber.io/docs/gherkin/reference/)

---

**Architecture conçue pour la scalabilité, maintenabilité et réutilisabilité.**
