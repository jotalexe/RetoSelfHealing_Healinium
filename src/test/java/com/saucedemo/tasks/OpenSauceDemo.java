package com.saucedemo.tasks;

import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.actions.Open;

/**
 * Tarea: navegar a la página principal de SauceDemo.
 */
public class OpenSauceDemo implements Task {

    public static OpenSauceDemo page() {
        return new OpenSauceDemo();
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        actor.attemptsTo(Open.url("https://www.saucedemo.com/"));
    }
}
