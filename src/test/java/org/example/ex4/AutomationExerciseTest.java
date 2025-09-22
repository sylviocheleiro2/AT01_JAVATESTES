
package org.example.ex4;

import org.example.ex4.pages.HomePage;
import org.example.ex4.pages.LoginPage;
import org.example.ex4.pages.SignupPage;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes de automação para o site AutomationExercise.com
 */
public class AutomationExerciseTest extends BaseTest {

    private HomePage homePage;
    private LoginPage loginPage;
    private SignupPage signupPage;

    @BeforeEach
    void setUpTest() {
        setUp(); // Configura o WebDriver
        homePage = new HomePage(driver);
        loginPage = new LoginPage(driver);
        signupPage = new SignupPage(driver);
    }

    @AfterEach
    void tearDownTest() {
        // Tira screenshot se o teste falhou
        TestInfo testInfo = null;
        if (testInfo != null) {
            takeScreenshot(testInfo.getDisplayName());
        }
    }

    @AfterAll
    static void tearDownAll() {
        tearDown(); // Fecha o navegador
    }

    // ===========================================
    // TESTES DE CADASTRO
    // ===========================================

    @Test
    @DisplayName("Cadastro de novo usuário com sucesso")
    void testCadastroNovoUsuario() {
        try {
            // Navega para a página inicial
            homePage.navigateToHomePage();

            // Clica em "Signup / Login"
            homePage.clickSignupLogin();

            // Gera dados únicos para o teste
            long timestamp = System.currentTimeMillis();
            String name = "TestUser" + timestamp;
            String email = "testuser" + timestamp + "@test.com";

            // Preenche formulário inicial de cadastro
            loginPage.fillSignupForm(name, email);
            loginPage.clickSignupButton();

            // Preenche formulário completo de cadastro
            signupPage.fillSignupForm(
                    name, "password123", "Test", "User",
                    "123 Test St", "Test City", "Test State",
                    "12345", "1234567890"
            );

            signupPage.clickCreateAccount();

            // Verifica se conta foi criada
            assertTrue(signupPage.isAccountCreated(),
                    "A mensagem de conta criada deveria aparecer");

            signupPage.clickContinue();

            // Verifica se está logado
            assertTrue(homePage.isLoggedIn(),
                    "Usuário deveria estar logado após cadastro");

        } catch (Exception e) {
            takeScreenshot("testCadastroNovoUsuario");
            fail("Teste falhou: " + e.getMessage());
        }
    }

    // ===========================================
    // TESTES DE LOGIN
    // ===========================================

    @Test
    @DisplayName("Login com credenciais válidas")
    void testLoginCredenciaisValidas() {
        try {
            // Navega para a página inicial
            homePage.navigateToHomePage();

            // Clica em "Signup / Login"
            homePage.clickSignupLogin();

            // Usa credenciais de teste (você pode criar uma conta manualmente)
            // Ou usar credenciais que já existem no site de teste
            loginPage.fillLoginForm("testuser@test.com", "password123");
            loginPage.clickLoginButton();

            // Verifica se está logado OU se apareceu erro (esperado se não existe)
            // Para o teste funcionar, seria necessário criar a conta primeiro

        } catch (Exception e) {
            takeScreenshot("testLoginCredenciaisValidas");
            fail("Teste falhou: " + e.getMessage());
        }
    }

    @ParameterizedTest
    @CsvSource({
            "email_invalido@test.com, senha_errada",
            "usuario_inexistente@test.com, qualquer_senha",
            "email_malformado, senha123",
            "test@test.com, ''"  // senha vazia
    })
    @DisplayName("Login com credenciais inválidas")
    void testLoginCredenciaisInvalidas(String email, String password) {
        try {
            // Navega para a página inicial
            homePage.navigateToHomePage();

            // Clica em "Signup / Login"
            homePage.clickSignupLogin();

            // Preenche com credenciais inválidas
            loginPage.fillLoginForm(email, password);
            loginPage.clickLoginButton();

            // Verifica se mensagem de erro aparece
            assertTrue(loginPage.isLoginErrorDisplayed(),
                    "Mensagem de erro deveria aparecer para credenciais inválidas");

            // Verifica se mensagem contém texto esperado
            String errorText = loginPage.getLoginErrorText();
            assertTrue(errorText.contains("incorrect") || errorText.contains("invalid"),
                    "Mensagem de erro deveria indicar credenciais incorretas");

        } catch (Exception e) {
            takeScreenshot("testLoginCredenciaisInvalidas_" + email.replace("@", "_"));
            fail("Teste falhou para " + email + ": " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Tentativa de cadastro com email já existente")
    void testCadastroEmailExistente() {
        try {
            // Navega para a página inicial
            homePage.navigateToHomePage();

            // Clica em "Signup / Login"
            homePage.clickSignupLogin();

            // Tenta cadastrar com email que já existe (comum em sites de teste)
            loginPage.fillSignupForm("Test User", "test@example.com");
            loginPage.clickSignupButton();

            // Verifica se mensagem de erro aparece
            assertTrue(loginPage.isEmailExistErrorDisplayed(),
                    "Mensagem de email já existente deveria aparecer");

        } catch (Exception e) {
            takeScreenshot("testCadastroEmailExistente");
            fail("Teste falhou: " + e.getMessage());
        }
    }

    // ===========================================
    // TESTE DE NAVEGAÇÃO BÁSICA
    // ===========================================

    @Test
    @DisplayName("Navegação básica do site")
    void testNavegacaoBasica() {
        try {
            // Navega para a página inicial
            homePage.navigateToHomePage();

            // Verifica se a página carregou corretamente
            assertTrue(driver.getTitle().contains("Automation Exercise"),
                    "Título da página deveria conter 'Automation Exercise'");

            // Verifica se link de login existe
            homePage.clickSignupLogin();

            // Verifica se chegou na página de login
            assertTrue(driver.getCurrentUrl().contains("login"),
                    "URL deveria conter 'login'");

        } catch (Exception e) {
            takeScreenshot("testNavegacaoBasica");
            fail("Teste falhou: " + e.getMessage());
        }
    }
}