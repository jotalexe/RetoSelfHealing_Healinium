package com.saucedemo.runner;

import io.cucumber.junit.CucumberOptions;
import net.serenitybdd.cucumber.CucumberWithSerenity;
import org.junit.runner.RunWith;

/**
 * Runner de Cucumber con integración de Serenity BDD.
 * Ejecuta todos los escenarios definidos en src/test/resources/features/.
 */
@RunWith(CucumberWithSerenity.class)
@CucumberOptions(
    features = "src/test/resources/features",
    glue     = "com.saucedemo.stepdefinitions",
    plugin   = {
        "pretty",
        "html:target/cucumber-reports/index.html",
        "json:target/cucumber-reports/cucumber.json"
    },
    snippets = CucumberOptions.SnippetType.CAMELCASE
)
public class LoginRunner {
}
