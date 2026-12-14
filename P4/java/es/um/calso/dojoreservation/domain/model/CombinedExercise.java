package es.um.calso.dojoreservation.domain.model;

import java.util.Objects;
import java.util.Set;

/**
 * Ejercicio combinado (CA-03.4): se compone de una parte técnica y otra física. Su duración es
 * la suma de ambas y cada parte responde de su propia regla (armas o intensidad).
 * Es un Exercise más (es-un) y tiene un técnico y un físico (tiene-un).
 */
public record CombinedExercise(String description, TechnicalExercise technical, PhysicalExercise physical)
        implements Exercise {

    public CombinedExercise {
        Objects.requireNonNull(technical, "Technical part is required");
        Objects.requireNonNull(physical, "Physical part is required");
    }

    @Override
    public int durationMinutes() {
        return technical.durationMinutes() + physical.durationMinutes();
    }

    @Override
    public boolean isIntensityAllowedFor(TrainingLevel level) {
        return physical.isIntensityAllowedFor(level);
    }

    @Override
    public boolean areRequiredWeaponsAvailableIn(Set<Weapon> availableWeapons) {
        return technical.areRequiredWeaponsAvailableIn(availableWeapons);
    }
}
