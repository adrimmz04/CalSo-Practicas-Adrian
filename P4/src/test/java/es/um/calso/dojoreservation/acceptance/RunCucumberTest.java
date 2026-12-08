package es.um.calso.dojoreservation.acceptance;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.JUNIT_PLATFORM_SHORT_NAMING_STRATEGY_EXAMPLE_NAME_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

/**
 * Suite de aceptación: ejecuta con Cucumber las features de src/test/resources/features
 * usando los pasos (glue) de este paquete. Su nombre termina en Test para que Surefire la descubra.
 * Cada fila de un Scenario Outline se nombra con su escenario (por ejemplo «BDD-02b - ...») en lugar de
 * «Example #1.2»: así Surefire no confunde filas de outlines distintos y cuenta cada escenario por separado.
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "es.um.calso.dojoreservation.acceptance")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "pretty, summary")
@ConfigurationParameter(key = JUNIT_PLATFORM_SHORT_NAMING_STRATEGY_EXAMPLE_NAME_PROPERTY_NAME, value = "pickle")
public class RunCucumberTest {
}
