@echo off
REM Script pour exécuter les tests Selenium avec Cucumber sous Windows

setlocal enabledelayedexpansion

cls
echo ========================================
echo Framework Selenium - Automation Tests
echo ========================================
echo.

REM Vérifier si Maven est installé
where mvn >nul 2>nul
if %errorlevel% neq 0 (
    echo Maven n'est pas installé!
    echo Veuillez installer Maven avant de continuer.
    pause
    exit /b 1
)

echo Maven detecte
echo.

echo Choisissez une option:
echo 1. Executer tous les tests
echo 2. Executer et generer un rapport
echo 3. Nettoyer et reinstaller les dependances
echo 4. Afficher les logs
echo.

set /p choice="Entrez votre choix (1-4): "

if "%choice%"=="1" (
    echo.
    echo Execution des tests...
    call mvn test
    if %errorlevel% equ 0 (
        echo.
        echo Tests executes avec succes!
    ) else (
        echo.
        echo Les tests ont echoue!
        exit /b 1
    )
) else if "%choice%"=="2" (
    echo.
    echo Execution des tests et generation du rapport...
    call mvn clean test
    call mvn cucumber:report
    echo.
    echo Rapport genere!
    echo Ouvrir: target\cucumber-reports\cucumber.html
) else if "%choice%"=="3" (
    echo.
    echo Nettoyage et reinstallation...
    call mvn clean install -DskipTests
    echo.
    echo Dependances installees!
) else if "%choice%"=="4" (
    echo.
    echo Affichage des logs...
    if exist "logs\automation_test.log" (
        type logs\automation_test.log
    ) else (
        echo Fichier de log non trouve!
    )
) else (
    echo Option invalide!
    exit /b 1
)

echo.
echo ========================================
pause
