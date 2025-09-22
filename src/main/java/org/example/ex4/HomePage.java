package org.example.ex4.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

/**
 * Page Object para a página inicial
 */
public class HomePage {
    private WebDriver driver;

    // Localizadores usando @FindBy (mais limpo)
    @FindBy(linkText = "Signup / Login")
    private WebElement signupLoginLink;

    @FindBy(xpath = "//a[contains(@href, '/logout')]")
    private WebElement logoutLink;

    // Construtor
    public HomePage(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    /**
     * Navega para a página inicial
     */
    public void navigateToHomePage() {
        driver.get("https://automationexercise.com");
    }

    /**
     * Clica no link "Signup / Login"
     */
    public void clickSignupLogin() {
        signupLoginLink.click();
    }

    /**
     * Verifica se está logado (link de logout existe)
     */
    public boolean isLoggedIn() {
        try {
            return logoutLink.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Faz logout
     */
    public void logout() {
        if (isLoggedIn()) {
            logoutLink.click();
        }
    }
}