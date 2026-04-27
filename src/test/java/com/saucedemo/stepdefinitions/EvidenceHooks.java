package com.saucedemo.stepdefinitions;

import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Scenario;
import net.thucydides.core.webdriver.ThucydidesWebDriverSupport;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Hooks de Cucumber para la toma de evidencias (screenshots) durante la ejecución de pruebas.
 *
 * <p>Estrategia de captura:</p>
 * <ul>
 *   <li>{@code @AfterStep}: adjunta un screenshot al reporte de Cucumber tras cada paso.</li>
 *   <li>{@code @After}: al finalizar el escenario, guarda la evidencia en disco si falló
 *       y siempre adjunta el estado final al reporte.</li>
 * </ul>
 *
 * <p>Serenity captura automáticamente screenshots después de cada paso gracias a la
 * configuración {@code take.screenshots = AFTER_EACH_STEP} en {@code serenity.conf}.
 * Estos hooks complementan esa captura integrando las evidencias también en el reporte
 * de Cucumber y guardándolas en {@code target/evidencias/} cuando un escenario falla.</p>
 */
public class EvidenceHooks {

    private static final String EVIDENCIAS_DIR = "target/evidencias";
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    /**
     * Captura un screenshot después de cada paso y lo adjunta al reporte de Cucumber.
     * Solo se ejecuta cuando el escenario está en curso (no si ya falló y el driver fue cerrado).
     */
    @AfterStep
    public void capturarEvidenciaPorPaso(Scenario scenario) {
        WebDriver driver = obtenerDriver();
        if (driver == null) {
            return;
        }
        try {
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            scenario.attach(screenshot, "image/png", "Paso: " + scenario.getName());
        } catch (Exception e) {
            System.err.println("[Evidencia] No se pudo capturar screenshot en el paso: " + e.getMessage());
        }
    }

    /**
     * Al finalizar el escenario:
     * <ul>
     *   <li>Siempre adjunta el screenshot final al reporte de Cucumber.</li>
     *   <li>Si el escenario falló, guarda el screenshot en {@code target/evidencias/} con
     *       el nombre del escenario, estado y timestamp.</li>
     * </ul>
     */
    @After(order = 100)
    public void capturarEvidenciaAlFinalizar(Scenario scenario) {
        WebDriver driver = obtenerDriver();
        if (driver == null) {
            return;
        }
        try {
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);

            // Adjuntar screenshot final al reporte de Cucumber
            String estado = scenario.isFailed() ? "FALLIDO" : "EXITOSO";
            scenario.attach(screenshot, "image/png", "Evidencia final [" + estado + "] - " + scenario.getName());

            // Si falló, persistir también en disco para revisión rápida
            if (scenario.isFailed()) {
                guardarEvidenciaLocal(screenshot, scenario.getName(), "FALLO");
            }
        } catch (Exception e) {
            System.err.println("[Evidencia] No se pudo capturar la evidencia final: " + e.getMessage());
        }
    }

    // -----------------------------------------------------------------------
    // Métodos auxiliares
    // -----------------------------------------------------------------------

    /**
     * Obtiene el WebDriver actual gestionado por Serenity/Thucydides.
     *
     * @return el driver activo, o {@code null} si no hay ninguno disponible.
     */
    private WebDriver obtenerDriver() {
        try {
            return ThucydidesWebDriverSupport.getDriver();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Persiste el screenshot en el directorio {@code target/evidencias/} con un nombre
     * que incluye el nombre sanitizado del escenario, el estado y un timestamp.
     *
     * @param screenshot bytes PNG del screenshot.
     * @param nombreEscenario nombre del escenario de Cucumber.
     * @param estado          etiqueta de estado, p. ej. {@code "FALLO"}.
     */
    private void guardarEvidenciaLocal(byte[] screenshot, String nombreEscenario, String estado) {
        try {
            Path dir = Paths.get(EVIDENCIAS_DIR);
            Files.createDirectories(dir);

            String timestamp = LocalDateTime.now().format(FORMATTER);
            String nombreSanitizado = sanitizarNombre(nombreEscenario);
            String nombreArchivo = nombreSanitizado + "_" + estado + "_" + timestamp + ".png";

            Path rutaArchivo = dir.resolve(nombreArchivo);
            Files.write(rutaArchivo, screenshot);

            System.out.println("[Evidencia] Screenshot guardado en: " + rutaArchivo.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("[Evidencia] Error al guardar screenshot en disco: " + e.getMessage());
        }
    }

    /**
     * Sanitiza el nombre del escenario para usarlo como nombre de archivo,
     * reemplazando caracteres no permitidos por guiones bajos y limitando la longitud.
     *
     * @param nombre nombre original del escenario.
     * @return nombre seguro para usar como nombre de archivo (máx. 80 caracteres).
     */
    private String sanitizarNombre(String nombre) {
        String sanitizado = nombre.replaceAll("[^a-zA-Z0-9_\\-]", "_");
        return sanitizado.substring(0, Math.min(sanitizado.length(), 80));
    }
}
