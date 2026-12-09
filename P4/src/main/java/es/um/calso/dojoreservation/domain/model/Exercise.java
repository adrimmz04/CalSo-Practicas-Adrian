package es.um.calso.dojoreservation.domain.model;

import java.util.Set;

/**
 * Ejercicio que forma parte del contenido de una propuesta detallada.
 * Cada tipo de ejercicio responde por sus propias restricciones; las que no le afectan
 * se cumplen por defecto. Así la propuesta evalúa cualquier ejercicio sin conocer su tipo.
 */
public interface Exercise {

    String description();

    int durationMinutes();

    /** Equilibrio entre partes (CA-03.5). Por defecto no aplica: solo el combinado tiene partes. */
    default boolean isBalanced() {
        return true;
    }

    /** Restricción de intensidad (CA-02.3). Por defecto no aplica. */
    default boolean isIntensityAllowedFor(TrainingLevel level) {
        return true;
    }

    /** Restricción de armas (CA-02.2). Por defecto no aplica. */
    default boolean areRequiredWeaponsAvailableIn(Set<Weapon> availableWeapons) {
        return true;
    }
}
