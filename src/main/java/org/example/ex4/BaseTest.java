package org.example.ex4;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;
import java.io.IOException;
import java.time.Duration;

/**
 * Classe base para configurar e gerenciar o WebDriver
 */
public class BaseTest {
    protected static WebDriver driver;
    protected static final String BASE_URL = "https://automationexercise.com";

    /**
     * Configura o WebDriver
     */
    public static void setUp() {
        if (driver == null) {
            WebDriverManager.chromedriver().setup();

            ChromeOptions options = new ChromeOptions();
            options.addArguments("--disable-notifications");
            options.addArguments("--disable-popup-blocking");
            options.addArguments("--start-maximized");

            driver = new ChromeDriver(options);
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        }
    }

    /**
     * Fecha o navegador
     */
    public static void tearDown() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    /**
     * Tira screenshot em caso de falha
     */
    public static void takeScreenshot(String testName) {
        if (driver != null) {
            try {
                TakesScreenshot takesScreenshot = (TakesScreenshot) driver;
                File screenshot = takesScreenshot.getScreenshotAs(OutputType.FILE);

                // Cria pasta screenshots se não existir
                File screenshotDir = new File("screenshots");
                if (!screenshotDir.exists()) {
                    screenshotDir.mkdirs();
                }

                String fileName = "screenshots/" + testName + "_" + System.currentTimeMillis() + ".png";
                FileUtils.copyFile(screenshot, new File(fileName));

                System.out.println("Screenshot salvo: " + fileName);

            } catch (IOException e) {
                System.out.println("Erro ao tirar screenshot: " + e.getMessage());
            }
        }
    }
}