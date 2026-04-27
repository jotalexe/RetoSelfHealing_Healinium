package com.saucedemo.questions;

import com.saucedemo.ui.LoginPage;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Question;
import net.serenitybdd.screenplay.questions.Text;

/**
 * Pregunta: ¿El título de la página de inventario muestra "Products"?
 */
public class ProductsPageTitle implements Question<String> {

    public static ProductsPageTitle displayed() {
        return new ProductsPageTitle();
    }

    @Override
    public String answeredBy(Actor actor) {
        return Text.of(LoginPage.PRODUCTS_TITLE).answeredBy(actor);
    }
}
