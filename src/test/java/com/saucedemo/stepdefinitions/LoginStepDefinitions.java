package com.saucedemo.stepdefinitions;

import com.saucedemo.questions.ProductsPageTitle;
import com.saucedemo.tasks.Login;
import com.saucedemo.tasks.OpenSauceDemo;
import io.cucumber.java.Before;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import net.serenitybdd.screenplay.actors.OnStage;
import net.serenitybdd.screenplay.actors.OnlineCast;

import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static net.serenitybdd.screenplay.actors.OnStage.theActorCalled;
import static net.serenitybdd.screenplay.actors.OnStage.theActorInTheSpotlight;
import static org.hamcrest.Matchers.equalToIgnoringCase;

/**
 * Definiciones de pasos para el escenario de login en SauceDemo.
 */
public class LoginStepDefinitions {

    @Before
    public void prepararEscena() {
        // Configura el escenario de Screenplay con un cast online (con WebDriver)
        OnStage.setTheStage(new OnlineCast());
    }

    @Dado("que el usuario está en la página de login de SauceDemo")
    public void elUsuarioEstaEnLaPaginaDeLogin() {
        theActorCalled("Usuario").attemptsTo(
            OpenSauceDemo.page()
        );
    }

    @Cuando("ingresa el usuario {string} y la contraseña {string}")
    public void ingresaCredenciales(String username, String password) {
        theActorInTheSpotlight().attemptsTo(
            Login.withCredentials(username, password)
        );
    }

    @Entonces("debería ver la página de inventario de productos con título {string}")
    public void deberiaVerLaPaginaDeInventario(String expectedTitle) {
        theActorInTheSpotlight().should(
            seeThat("el título de la página de inventario",
                ProductsPageTitle.displayed(),
                equalToIgnoringCase(expectedTitle))
        );
    }
}
