package br.com.locadora.selenium;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class FilmeCrudSeleniumTest {

    private static WebDriver driver;
    private static WebDriverWait wait;
    private static final String BASE_URL = "http://localhost:5173";

    @BeforeAll
    static void setUp() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterAll
    static void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @Order(1)
    void pageLoadsWithTitle() {
        driver.get(BASE_URL);
        WebElement title = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.cssSelector("[data-testid='app-title']")));
        assertEquals("Locadora de Filmes", title.getText());
    }

    @Test
    @Order(2)
    void tableShowsEmptyMessage() {
        driver.get(BASE_URL);
        WebElement empty = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.cssSelector("[data-testid='empty-message']")));
        assertTrue(empty.getText().contains("Nenhum filme cadastrado"));
    }

    @Test
    @Order(3)
    void tableHasCorrectColumns() {
        driver.get(BASE_URL);
        WebElement table = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.cssSelector("[data-testid='filme-table']")));
        List<WebElement> headers = table.findElements(By.tagName("th"));
        assertEquals(7, headers.size());
        assertEquals("ID", headers.get(0).getText());
        assertEquals("Título", headers.get(1).getText());
        assertEquals("Diretor", headers.get(2).getText());
        assertEquals("Ano", headers.get(3).getText());
        assertEquals("Gênero", headers.get(4).getText());
        assertEquals("Disponível", headers.get(5).getText());
        assertEquals("Ações", headers.get(6).getText());
    }

    @Test
    @Order(4)
    void validationErrorsOnEmptySubmit() {
        driver.get(BASE_URL);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("[data-testid='btn-submit']")));
        driver.findElement(By.cssSelector("[data-testid='btn-submit']")).click();

        WebElement errorTitulo = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.cssSelector("[data-testid='error-titulo']")));
        assertTrue(errorTitulo.isDisplayed());

        WebElement errorDiretor = driver.findElement(By.cssSelector("[data-testid='error-diretor']"));
        assertTrue(errorDiretor.isDisplayed());
    }

    @Test
    @Order(5)
    void createFilm() {
        driver.get(BASE_URL);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("[data-testid='input-titulo']")));

        driver.findElement(By.cssSelector("[data-testid='input-titulo']")).sendKeys("Matrix");
        driver.findElement(By.cssSelector("[data-testid='input-diretor']")).sendKeys("Wachowski");
        driver.findElement(By.cssSelector("[data-testid='input-ano']")).sendKeys("1999");
        driver.findElement(By.cssSelector("[data-testid='input-genero']")).sendKeys("Sci-Fi");
        driver.findElement(By.cssSelector("[data-testid='btn-submit']")).click();

        WebElement alert = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.cssSelector("[data-testid='alert-text']")));
        assertTrue(alert.getText().contains("cadastrado com sucesso"));

        WebElement titulo = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.cssSelector("[data-testid='filme-titulo']")));
        assertEquals("Matrix", titulo.getText());
    }

    @Test
    @Order(6)
    void editFilm() {
        driver.get(BASE_URL);
        WebElement editBtn = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.cssSelector("[data-testid='btn-edit']")));
        editBtn.click();

        WebElement tituloInput = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.cssSelector("[data-testid='input-titulo']")));

        tituloInput.clear();
        tituloInput.sendKeys("Matrix Reloaded");

        driver.findElement(By.cssSelector("[data-testid='btn-submit']")).click();

        WebElement alert = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.cssSelector("[data-testid='alert-text']")));
        assertTrue(alert.getText().contains("atualizado com sucesso"));
    }

    @Test
    @Order(7)
    void cancelDeleteKeepsFilm() {
        driver.get(BASE_URL);
        WebElement deleteBtn = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.cssSelector("[data-testid='btn-delete']")));
        deleteBtn.click();

        WebElement dialog = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.cssSelector("[data-testid='confirm-dialog']")));
        assertTrue(dialog.isDisplayed());

        driver.findElement(By.cssSelector("[data-testid='confirm-cancel']")).click();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("[data-testid='confirm-dialog']")));

        WebElement titulo = driver.findElement(By.cssSelector("[data-testid='filme-titulo']"));
        assertNotNull(titulo);
    }

    @Test
    @Order(8)
    void deleteFilmWithConfirmation() {
        driver.get(BASE_URL);
        WebElement deleteBtn = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.cssSelector("[data-testid='btn-delete']")));
        deleteBtn.click();

        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("[data-testid='confirm-dialog']")));
        driver.findElement(By.cssSelector("[data-testid='confirm-ok']")).click();

        WebElement alert = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.cssSelector("[data-testid='alert-text']")));
        assertTrue(alert.getText().contains("excluído com sucesso"));

        WebElement empty = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.cssSelector("[data-testid='empty-message']")));
        assertTrue(empty.getText().contains("Nenhum filme cadastrado"));
    }
}
