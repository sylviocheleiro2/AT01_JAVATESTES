package org.example.ex4.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

/**
 * Page Object para a página de login/cadastro
 */
public class LoginPage {
    private WebDriver driver;

    // Elementos de cadastro (signup)
    @FindBy(name = "name")
    private WebElement signupNameField;

    @FindBy(xpath = "//input[@data-qa='signup-email']")
    private WebElement signupEmailField;

    @FindBy(xpath = "//button[@data-qa='signup-button']")
    private WebElement signupButton;

    // Elementos de login
    @FindBy(xpath = "//input[@data-qa='login-email']")
    private WebElement loginEmailField;

    @FindBy(xpath = "//input[@data-qa='login-password']")
    private WebElement loginPasswordField;

    @FindBy(xpath = "//button[@data-qa='login-button']")
    private WebElement loginButton;

    // Mensagens de erro
    @FindBy(xpath = "//p[contains(text(), 'Your email or password is incorrect')]")
    private WebElement loginErrorMessage;

    @FindBy(xpath = "//p[contains(text(), 'Email Address already exist')]")
    private WebElement emailExistErrorMessage;

    // Construtor
    public LoginPage(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    /**
     * Preenche dados de cadastro
     */
    public void fillSignupForm(String name, String email) {
        signupNameField.clear();
        signupNameField.sendKeys(name);

        signupEmailField.clear();
        signupEmailField.sendKeys(email);
    }

    /**
     * Clica no botão de cadastro
     */
    public void clickSignupButton() {
        signupButton.click();
    }

    /**
     * Preenche dados de login
     */
    public void fillLoginForm(String email, String password) {
        loginEmailField.clear();
        loginEmailField.sendKeys(email);

        loginPasswordField.clear();
        loginPasswordField.sendKeys(password);
    }

    /**
     * Clica no botão de login
     */
    public void clickLoginButton() {
        loginButton.click();
    }

    /**
     * Verifica se mensagem de erro de login aparece
     */
    public boolean isLoginErrorDisplayed() {
        try {
            return loginErrorMessage.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Verifica se mensagem de email já existe aparece
     */
    public boolean isEmailExistErrorDisplayed() {
        try {
            return emailExistErrorMessage.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Obtém texto da mensagem de erro de login
     */
    public String getLoginErrorText() {
        try {
            return loginErrorMessage.getText();
        } catch (Exception e) {
            return "";
        }
    }
}