package es.um.calso.dojoreservation.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Prueba de clase de Intensity: tabla completa de CA-02.3 (nivel de la sesión x intensidad).
 */
class IntensityTest {

    @ParameterizedTest(name = "{1} en sesión {0} -> permitida: {2}")
    @CsvSource({
        "BEGINNER,     LOW,    true",
        "BEGINNER,     MEDIUM, false",
        "BEGINNER,     HIGH,   false",
        "INTERMEDIATE, LOW,    true",
        "INTERMEDIATE, MEDIUM, true",
        "INTERMEDIATE, HIGH,   false",
        "ADVANCED,     LOW,    true",
        "ADVANCED,     MEDIUM, true",
        "ADVANCED,     HIGH,   true"
    })
    void testGivenSessionLevelWhenCheckIntensityThenAllowedOnlyAsAgreed(TrainingLevel level, Intensity intensity,
                                                                         boolean allowed) {
        assertEquals(allowed, intensity.isAllowedFor(level));
    }
}
