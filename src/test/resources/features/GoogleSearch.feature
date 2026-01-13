# language: fr
Fonctionnalité: Tester la recherche sur Google
  En tant qu'utilisateur
  Je veux pouvoir effectuer une recherche sur Google
  Afin de trouver des informations

  Scénario: Rechercher un terme sur Google
    Étant donné l'utilisateur ouvre la page Google
    Quand l'utilisateur entre "Selenium WebDriver" dans la barre de recherche
    Et l'utilisateur appuie sur Entrée
    Alors les résultats de recherche doivent s'afficher
    Et le titre de la page doit contenir "Selenium WebDriver"

  Scénario: Rechercher un autre terme
    Étant donné l'utilisateur ouvre la page Google
    Quand l'utilisateur entre "Test Automation" dans la barre de recherche
    Et l'utilisateur appuie sur Entrée
    Alors les résultats de recherche doivent s'afficher
    Et le titre de la page doit contenir "Test Automation"
