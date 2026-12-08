package com.fca.calidad.funcionales;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class MernCrudFuncionalesTest {

    private static final String BASE_URL = "https://mern-crud-mpfr.onrender.com/";

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        driver.get(BASE_URL);
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * Abre el modal "Add User", llena los campos del formulario y envía el registro.
     */
    private void abrirModalYRegistrarUsuario(String nombre, String email, String edad, String genero) {
        WebElement btnAddNew = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(text(),'Add New')]")));
        btnAddNew.click();

        WebElement inputName = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("name")));
        inputName.clear();
        inputName.sendKeys(nombre);

        WebElement inputEmail = driver.findElement(By.name("email"));
        inputEmail.clear();
        inputEmail.sendKeys(email);

        WebElement inputAge = driver.findElement(By.name("age"));
        inputAge.clear();
        inputAge.sendKeys(edad);

        WebElement dropdownGenero = driver.findElement(By.cssSelector("div.ui.selection.dropdown"));
        dropdownGenero.click();
        WebElement opcionGenero = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[@role='option']//span[text()='" + genero + "']")));
        opcionGenero.click();

        WebElement btnAdd = driver.findElement(
                By.cssSelector("form.ui.form button.ui.green.right.floated.button"));
        btnAdd.click();
    }

    private void cerrarModal() {
        WebElement iconoCerrar = wait.until(
                ExpectedConditions.elementToBeClickable(By.cssSelector("div.ui.modal i.close.icon")));
        iconoCerrar.click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("div.ui.modal.visible.active")));
    }

    @Test
    public void testCrearUsuarioCaminoFeliz() {
        String emailUnico = "usuario_" + System.currentTimeMillis() + "@correo.com";

        abrirModalYRegistrarUsuario("Angeles Salas", emailUnico, "25", "Female");

        WebElement mensajeExito = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.green.success.message")));
        assertThat(mensajeExito.getText()).contains("Nice one!");

        cerrarModal();

        WebElement celdaEmail = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//table//td[text()='" + emailUnico + "']")));
        assertThat(celdaEmail.isDisplayed()).isTrue();
    }

    @Test
    public void testCrearUsuarioCorreoRepetido() {
        String emailRepetido = "repetido_" + System.currentTimeMillis() + "@correo.com";

        // 1. Registrar usuario inicial
        abrirModalYRegistrarUsuario("Primer Usuario", emailRepetido, "28", "Male");
        WebElement mensajeExito = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.green.success.message")));
        assertThat(mensajeExito.getText()).contains("Nice one!");
        cerrarModal();

        // 2. Intentar registrar otro usuario con el mismo correo
        abrirModalYRegistrarUsuario("Segundo Usuario", emailRepetido, "30", "Female");

        WebElement mensajeAdvertencia = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.yellow.warning.message")));
        assertThat(mensajeAdvertencia.getText()).contains("Woah!");
        assertThat(mensajeAdvertencia.getText()).containsIgnoringCase("email");
    }
}
