package org.example.ex4.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;

/**
 * Page Object para a página de cadastro completo
 */
public class SignupPage {
    private WebDriver driver;

    // Elementos do formulário de cadastro
    @FindBy(id = "id_gender1")
    private WebElement titleMr;

    @FindBy(id = "name")
    private WebElement nameField;

    @FindBy(id = "password")
    private WebElement passwordField;

    @FindBy(id = "days")
    private WebElement dayDropdown;

    @FindBy(id = "months")
    private WebElement monthDropdown;

    @FindBy(id = "years")
    private WebElement yearDropdown;

    @FindBy(id = "first_name")
    private WebElement firstNameField;

    @FindBy(id = "last_name")
    private WebElement lastNameField;

    @FindBy(id = "address1")
    private WebElement addressField;

    @FindBy(id = "country")
    private WebElement countryDropdown;

    @FindBy(id = "state")
    private WebElement stateField;

    @FindBy(id = "city")
    private WebElement cityField;

    @FindBy(id = "zipcode")
    private WebElement zipcodeField;

    @FindBy(id = "mobile_number")
    private WebElement mobileField;

    @FindBy(xpath = "//button[@data-qa='create-account']")
    private WebElement createAccountButton;

    @FindBy(xpath = "//h2[@data-qa='account-created']")
    private WebElement accountCreatedMessage;

    @FindBy(xpath = "//a[@data-qa='continue-button']")
    private WebElement continueButton;

    // Construtor
    public SignupPage(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    /**
     * Preenche o formulário completo de cadastro
     */
    public void fillSignupForm(String name, String password, String firstName,
                               String lastName, String address, String city,
                               String state, String zipcode, String mobile) {

        // Seleciona título Mr.
        titleMr.click();

        // Preenche senha (nome já vem preenchido)
        passwordField.clear();
        passwordField.sendKeys(password);

        // Seleciona data de nascimento
        Select daySelect = new Select(dayDropdown);
        daySelect.selectByValue("1");

        Select monthSelect = new Select(monthDropdown);
        monthSelect.selectByValue("1");

        Select yearSelect = new Select(yearDropdown);
        yearSelect.selectByValue("1990");

        // Preenche informações pessoais
        firstNameField.clear();
        firstNameField.sendKeys(firstName);

        lastNameField.clear();
        lastNameField.sendKeys(lastName);

        addressField.clear();
        addressField.sendKeys(address);

        // Seleciona país
        Select countrySelect = new Select(countryDropdown);
        countrySelect.selectByVisibleText("United States");

        stateField.clear();
        stateField.sendKeys(state);

        cityField.clear();
        cityField.sendKeys(city);

        zipcodeField.clear();
        zipcodeField.sendKeys(zipcode);

        mobileField.clear();
        mobileField.sendKeys(mobile);
    }

    /**
     * Clica no botão "Create Account"
     */
    public void clickCreateAccount() {
        createAccountButton.click();
    }

    /**
     * Verifica se a conta foi criada com sucesso
     */
    public boolean isAccountCreated() {
        try {
            return accountCreatedMessage.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Clica no botão "Continue"
     */
    public void clickContinue() {
        continueButton.click();
    }
}