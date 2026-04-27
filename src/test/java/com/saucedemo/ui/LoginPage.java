package com.saucedemo.ui;

import net.serenitybdd.screenplay.targets.Target;

/**
 * Localizadores de la página de login y del inventario de SauceDemo.
 */
public class LoginPage {

    // ── Formulario de login ──────────────────────────────────────────────────
    public static final Target USERNAME_FIELD =
        Target.the("campo de usuario").locatedBy("#user-name");

    public static final Target PASSWORD_FIELD =
        Target.the("campo de contraseña").locatedBy("#password");

    public static final Target LOGIN_BUTTON =
        Target.the("botón Login").locatedBy("#login-button");

    public static final Target ERROR_MESSAGE =
        Target.the("mensaje de error").locatedBy("[data-test='error']");

    // ── Página de inventario (post-login) ────────────────────────────────────
    public static final Target PRODUCTS_TITLE =
        Target.the("título de productos").locatedBy(".title");
}
