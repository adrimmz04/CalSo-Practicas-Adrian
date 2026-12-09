package es.um.calso.dojoreservation.domain.model;

import java.util.Set;

/**
 * Ejercicio técnico: puede requerir armas del dojo (el conjunto puede estar vacío).
 */
public record TechnicalExercise(String description, int durationMinutes, Set<Weapon> requiredWeapons)
        implements Exercise {

    public TechnicalExercise {
        requiredWeapons = Set.copyOf(requiredWeapons);
    }

    @Override
    public boolean areRequiredWeaponsAvailableIn(Set<Weapon> availableWeapons) {
        return availableWeapons.containsAll(requiredWeapons);
    }
}
