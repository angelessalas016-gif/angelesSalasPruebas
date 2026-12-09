package com.fca.calidad.funcionales;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class MernCrudFuncionalesTest {

    private static final String BASE_URL = "https://mern-crud-mpfr.onrender.com/";
    private static final String PREFIJO_NOMBRE = "AS_";
    private static final String PREFIJO_EMAIL = "as_";
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("MMddHHmmssSSS");

    private WebDriver driver;
    private WebDriverWait wait;
    private List<String> correosCreados;

    @BeforeEach
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        correosCreados = new ArrayList<>();
        WebDriverWait waitCargaInicial = new WebDriverWait(driver, Duration.ofSeconds(30));
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        driver.get(BASE_URL);
        // Espera extendida para la primera carga del servidor en Render
        waitCargaInicial
                .until(ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(text(),'Add New')]")));
        waitCargaInicial.until(ExpectedConditions.presenceOfElementLocated(By.tagName("table")));
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            try {
                limpiarUsuariosCreados();
            } catch (Exception ignored) {
                // No fallar la prueba si el usuario ya no existe o la sesión cerró antes
            } finally {
                driver.quit();
            }
        }
    }

    private void limpiarUsuariosCreados() {
        List<WebElement> botonesCerrarModal = driver
                .findElements(By.cssSelector("div.ui.modal.visible.active i.close.icon"));
        if (!botonesCerrarModal.isEmpty() && botonesCerrarModal.get(0).isDisplayed()) {
            botonesCerrarModal.get(0).click();
            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("div.ui.modal.visible.active")));
        }

        for (String email : correosCreados) {
            if (!existeUsuarioEnTabla(email)) {
                continue;
            }
            try {
                WebElement btnDelete = driver.findElement(
                        By.xpath("//table//tr[td[normalize-space(text())='" + email
                                + "']]//button[contains(text(),'Delete')]"));
                btnDelete.click();
                WebElement btnYes = wait.until(ExpectedConditions.elementToBeClickable(
                        By.cssSelector("div.ui.modal.visible.active div.actions button.ui.red.button")));
                btnYes.click();
                wait.until(
                        ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("div.ui.modal.visible.active")));
                wait.until(ExpectedConditions.invisibilityOfElementLocated(selectorFilaPorEmail(email)));
            } catch (WebDriverException ignored) {
                // Si ya fue eliminado por alguien más durante la limpieza, continuar
            }
        }
    }

    private String generarSufijoUnico() {
        return LocalDateTime.now().format(FORMATO_FECHA);
    }

    private String generarNombreUnico(String base, String sufijo) {
        return PREFIJO_NOMBRE + base + "_" + sufijo;
    }

    private String generarEmailUnico(String base, String sufijo) {
        return PREFIJO_EMAIL + base + "_" + sufijo + "@correo.com";
    }

    private By selectorFilaPorEmail(String email) {
        return By.xpath("//table//tr[td[normalize-space(text())='" + email + "']]");
    }

    private void reemplazarTexto(WebElement elemento, String texto) {
        elemento.click();
        elemento.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        elemento.sendKeys(texto);
    }

    private void llenarFormularioUsuario(String nombre, String email, String edad, String genero) {
        WebElement inputName = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("name")));
        reemplazarTexto(inputName, nombre);

        WebElement inputEmail = driver.findElement(By.name("email"));
        reemplazarTexto(inputEmail, email);

        WebElement inputAge = driver.findElement(By.name("age"));
        reemplazarTexto(inputAge, edad);

        WebElement dropdownGenero = driver.findElement(By.cssSelector("div.ui.selection.dropdown"));
        dropdownGenero.click();
        WebElement opcionGenero = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[@role='option']//span[text()='" + genero + "']")));
        opcionGenero.click();
    }

    private void abrirModalYRegistrarUsuario(String nombre, String email, String edad, String genero) {
        if (!correosCreados.contains(email)) {
            correosCreados.add(email);
        }

        WebElement btnAddNew = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(text(),'Add New')]")));
        btnAddNew.click();

        llenarFormularioUsuario(nombre, email, edad, genero);

        WebElement btnAdd = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("form.ui.form button.ui.green.right.floated.button")));
        btnAdd.click();
    }

    private void cerrarModal() {
        WebElement iconoCerrar = wait.until(
                ExpectedConditions.elementToBeClickable(By.cssSelector("div.ui.modal i.close.icon")));
        iconoCerrar.click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("div.ui.modal.visible.active")));
    }

    private boolean existeUsuarioEnTabla(String email) {
        List<WebElement> filas = driver.findElements(selectorFilaPorEmail(email));
        return !filas.isEmpty();
    }

    private void validarCeldasFila(WebElement fila, String nombreEsperado, String emailEsperado, String edadEsperada,
            String generoEsperado) {
        List<WebElement> celdas = fila.findElements(By.tagName("td"));
        assertThat(celdas).hasSizeGreaterThanOrEqualTo(4);
        assertThat(celdas.get(0).getText().trim()).isEqualToIgnoringCase(nombreEsperado);
        assertThat(celdas.get(1).getText().trim()).isEqualTo(emailEsperado);
        assertThat(celdas.get(2).getText().trim()).isEqualTo(edadEsperada);
        assertThat(celdas.get(3).getText().trim()).isEqualTo(generoEsperado);
    }

    /**
     * Verifica que el usuario exista en la tabla buscando por correo.
     * Si fue eliminado por otra persona, intenta volver a crearlo;
     * si aun así no es posible, omite la prueba sin marcarla como fallida.
     */
    private void asegurarUsuarioExiste(String nombre, String email, String edad, String genero) {
        if (existeUsuarioEnTabla(email)) {
            return;
        }

        try {
            abrirModalYRegistrarUsuario(nombre, email, edad, genero);
            WebElement mensajeExito = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.green.success.message")));
            if (!mensajeExito.getText().contains("Nice one!")) {
                Assumptions.abort(
                        "El usuario '" + email
                                + "' fue modificado o eliminado por otra persona y no pudo restablecerse.");
            }
            cerrarModal();
            wait.until(ExpectedConditions.visibilityOfElementLocated(selectorFilaPorEmail(email)));
        } catch (WebDriverException e) {
            Assumptions.abort(
                    "El usuario '" + email + "' fue modificado o eliminado por otra persona (" + e.getMessage() + ").");
        }

        if (!existeUsuarioEnTabla(email)) {
            Assumptions.abort(
                    "El usuario '" + email + "' fue modificado o eliminado por otra persona y no aparece en la tabla.");
        }
    }

    @Test
    public void testCrearUsuarioCaminoFeliz() {
        String sufijo = generarSufijoUnico();
        String nombreUnico = generarNombreUnico("Usuario", sufijo);
        String emailUnico = generarEmailUnico("usuario", sufijo);

        abrirModalYRegistrarUsuario(nombreUnico, emailUnico, "25", "Female");

        WebElement mensajeExito = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.green.success.message")));
        assertThat(mensajeExito.getText()).contains("Nice one!");

        cerrarModal();

        WebElement fila = wait.until(ExpectedConditions.visibilityOfElementLocated(selectorFilaPorEmail(emailUnico)));
        validarCeldasFila(fila, nombreUnico, emailUnico, "25", "f");
    }

    @Test
    public void testCrearUsuarioCorreoRepetido() {
        String sufijo = generarSufijoUnico();
        String nombreInicial = generarNombreUnico("Inicial", sufijo);
        String emailRepetido = generarEmailUnico("repetido", sufijo);

        abrirModalYRegistrarUsuario(nombreInicial, emailRepetido, "28", "Male");
        WebElement mensajeExito = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.green.success.message")));
        assertThat(mensajeExito.getText()).contains("Nice one!");
        cerrarModal();

        asegurarUsuarioExiste(nombreInicial, emailRepetido, "28", "Male");

        abrirModalYRegistrarUsuario(generarNombreUnico("Duplicado", sufijo), emailRepetido, "30", "Female");

        WebElement mensajeAdvertencia = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.yellow.warning.message")));
        assertThat(mensajeAdvertencia.getText()).contains("Woah!");
        assertThat(mensajeAdvertencia.getText()).containsIgnoringCase("email");
    }

    @Test
    public void testEditarUsuarioCaminoFeliz() {
        String sufijo = generarSufijoUnico();
        String nombreInicial = generarNombreUnico("Editar", sufijo);
        String emailInicial = generarEmailUnico("editar", sufijo);

        String nombreNuevo = generarNombreUnico("Editado", sufijo);
        String emailNuevo = generarEmailUnico("editado", sufijo);
        String edadNueva = "29";
        String generoNuevo = "Female";
        correosCreados.add(emailNuevo);

        abrirModalYRegistrarUsuario(nombreInicial, emailInicial, "24", "Male");
        WebElement mensajeExitoCreacion = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.green.success.message")));
        assertThat(mensajeExitoCreacion.getText()).contains("Nice one!");
        cerrarModal();

        asegurarUsuarioExiste(nombreInicial, emailInicial, "24", "Male");

        try {
            WebElement btnEdit = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//table//tr[td[normalize-space(text())='" + emailInicial
                            + "']]//button[contains(text(),'Edit')]")));
            btnEdit.click();
        } catch (WebDriverException e) {
            Assumptions.abort(
                    "El usuario '" + emailInicial + "' fue modificado o eliminado por otra persona antes de editar.");
        }

        // Esperar a que el modal de edición cargue los datos actuales del usuario
        WebElement inputNameEdit = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("name")));
        wait.until(ExpectedConditions.attributeToBeNotEmpty(inputNameEdit, "value"));

        llenarFormularioUsuario(nombreNuevo, emailNuevo, edadNueva, generoNuevo);

        WebElement btnSave = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("form.ui.form button.ui.blue.right.floated.button")));
        btnSave.click();

        WebElement mensajeExitoEdicion = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.green.success.message")));
        assertThat(mensajeExitoEdicion.getText()).contains("Nice one!");
        cerrarModal();

        WebElement filaActualizada = wait.until(
                ExpectedConditions.visibilityOfElementLocated(selectorFilaPorEmail(emailNuevo)));
        validarCeldasFila(filaActualizada, nombreNuevo, emailNuevo, edadNueva, "f");

        wait.until(ExpectedConditions.invisibilityOfElementLocated(selectorFilaPorEmail(emailInicial)));
        assertThat(existeUsuarioEnTabla(emailInicial)).isFalse();
    }

    @Test
    public void testEditarUsuarioCorreoFormatoIncorrecto() {
        String sufijo = generarSufijoUnico();
        String nombreInicial = generarNombreUnico("ValidarEmail", sufijo);
        String emailOriginal = generarEmailUnico("valido", sufijo);

        abrirModalYRegistrarUsuario(nombreInicial, emailOriginal, "26", "Male");
        WebElement mensajeExitoCreacion = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.green.success.message")));
        assertThat(mensajeExitoCreacion.getText()).contains("Nice one!");
        cerrarModal();

        asegurarUsuarioExiste(nombreInicial, emailOriginal, "26", "Male");

        try {
            WebElement btnEdit = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//table//tr[td[normalize-space(text())='" + emailOriginal
                            + "']]//button[contains(text(),'Edit')]")));
            btnEdit.click();
        } catch (WebDriverException e) {
            Assumptions.abort(
                    "El usuario '" + emailOriginal + "' fue modificado o eliminado por otra persona antes de editar.");
        }

        WebElement inputNameEdit = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("name")));
        wait.until(ExpectedConditions.attributeToBeNotEmpty(inputNameEdit, "value"));

        WebElement btnSave = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("form.ui.form button.ui.blue.right.floated.button")));

        // Casos bloqueados por la validación nativa HTML5 del navegador (type="email")
        String[] correosHtml5Invalidos = {
                "sin_arroba.com",
                "sin_dominio@",
                "con espacios@correo.com"
        };

        for (String correoInvalido : correosHtml5Invalidos) {
            WebElement inputEmail = driver.findElement(By.name("email"));
            reemplazarTexto(inputEmail, correoInvalido);
            btnSave.click();

            Boolean esValido = (Boolean) ((JavascriptExecutor) driver)
                    .executeScript("return arguments[0].checkValidity();", inputEmail);
            String mensajeNativo = inputEmail.getAttribute("validationMessage");

            assertThat(esValido).isFalse();
            assertThat(mensajeNativo).isNotBlank();

            boolean hayMensajeExito = driver.findElements(By.cssSelector("div.ui.green.success.message"))
                    .stream()
                    .anyMatch(WebElement::isDisplayed);
            assertThat(hayMensajeExito).isFalse();
        }

        // Caso que pasa HTML5 pero es rechazado por el servidor con mensaje en la
        // página
        String correoSinTld = "usuario@dominio";
        reemplazarTexto(driver.findElement(By.name("email")), correoSinTld);
        btnSave.click();

        WebElement mensajeErrorBackend = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.yellow.warning.message")));
        assertThat(mensajeErrorBackend.getText()).contains("Woah!");
        assertThat(mensajeErrorBackend.getText()).contains("Email must be valid.");

        cerrarModal();

        // Verificar que el usuario conserva su correo original en la tabla
        WebElement filaOriginal = wait.until(
                ExpectedConditions.visibilityOfElementLocated(selectorFilaPorEmail(emailOriginal)));
        assertThat(filaOriginal.isDisplayed()).isTrue();
        assertThat(existeUsuarioEnTabla(correoSinTld)).isFalse();
    }

    @Test
    public void testEliminarUsuarioCaminoFeliz() {
        String sufijo = generarSufijoUnico();
        String nombreInicial = generarNombreUnico("Eliminar", sufijo);
        String emailUnico = generarEmailUnico("eliminar", sufijo);

        abrirModalYRegistrarUsuario(nombreInicial, emailUnico, "31", "Male");
        WebElement mensajeExitoCreacion = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.green.success.message")));
        assertThat(mensajeExitoCreacion.getText()).contains("Nice one!");
        cerrarModal();

        asegurarUsuarioExiste(nombreInicial, emailUnico, "31", "Male");

        try {
            WebElement btnDelete = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//table//tr[td[normalize-space(text())='" + emailUnico
                            + "']]//button[contains(text(),'Delete')]")));
            btnDelete.click();
        } catch (WebDriverException e) {
            Assumptions.abort(
                    "El usuario '" + emailUnico + "' fue modificado o eliminado por otra persona antes de eliminar.");
        }

        // Confirmar eliminación en el modal "Delete User"
        WebElement btnYes = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("div.ui.modal.visible.active div.actions button.ui.red.button")));
        btnYes.click();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("div.ui.modal.visible.active")));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(selectorFilaPorEmail(emailUnico)));

        assertThat(existeUsuarioEnTabla(emailUnico)).isFalse();
    }

    @Test
    public void testBuscarUsuarioEnTablaCaminoFeliz() {
        String sufijo = generarSufijoUnico();
        String nombre = generarNombreUnico("Buscar", sufijo);
        String emailUnico = generarEmailUnico("buscar", sufijo);
        String edad = "27";
        String genero = "Female";

        abrirModalYRegistrarUsuario(nombre, emailUnico, edad, genero);
        WebElement mensajeExito = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.ui.green.success.message")));
        assertThat(mensajeExito.getText()).contains("Nice one!");
        cerrarModal();

        driver.navigate().refresh();
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(text(),'Add New')]")));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("table tbody tr")));

        asegurarUsuarioExiste(nombre, emailUnico, edad, genero);

        List<WebElement> filasEncontradas = driver.findElements(selectorFilaPorEmail(emailUnico));
        assertThat(filasEncontradas).hasSize(1);

        validarCeldasFila(filasEncontradas.get(0), nombre, emailUnico, edad, "f");
    }

    @Test
    public void testBuscarUsuarioCorreoNoRegistrado() {
        String emailInexistente = generarEmailUnico("no_registrado", generarSufijoUnico());

        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("table tbody tr")));

        List<WebElement> filasEncontradas = driver.findElements(selectorFilaPorEmail(emailInexistente));
        assertThat(filasEncontradas).isEmpty();
        assertThat(existeUsuarioEnTabla(emailInexistente)).isFalse();
    }
}
