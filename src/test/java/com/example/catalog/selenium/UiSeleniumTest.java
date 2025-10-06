package com.example.catalog.selenium;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class UiSeleniumTest {

    @LocalServerPort
    int port;

    WebDriver driver;
    WebDriverWait wait;

    @BeforeEach
    void setUp() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions opts = new ChromeOptions();
        opts.addArguments( "--window-size=1280,900");
        driver = new ChromeDriver(opts);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) driver.quit();
    }

    @Test
    void criarEListarProdutoViaUI() {
        String base = "http://localhost:" + port + "/ui.html";
        driver.get(base);


        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("product-list")));


        driver.findElement(By.id("name")).clear();
        driver.findElement(By.id("name")).sendKeys("Selenium Cam");
        driver.findElement(By.id("price")).clear();
        driver.findElement(By.id("price")).sendKeys("999.90");
        driver.findElement(By.id("stock")).clear();
        driver.findElement(By.id("stock")).sendKeys("7");
        driver.findElement(By.id("add-btn")).click();

        driver.findElement(By.id("refresh-btn")).click();

        ExpectedCondition<Boolean> tabelaContemProduto =
                drv -> driver.findElement(By.id("product-list"))
                        .getText().toLowerCase().contains("selenium cam");

        wait.until(tabelaContemProduto);

        String tableText = driver.findElement(By.id("product-list")).getText().toLowerCase();
        assertTrue(tableText.contains("selenium cam"));
    }
}
