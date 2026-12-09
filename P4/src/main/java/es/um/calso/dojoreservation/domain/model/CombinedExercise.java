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

    /** Las dos partes deben durar más de 0 minutos, no solo su suma (CA-03.4). */
    @Override
    public boolean hasPositiveDuration() {
        return technical.hasPositiveDuration() && physical.hasPositiveDuration();
    }

    /**
     * Equilibrio propio del combinado (CA-03.5): cada parte ocupa al menos el 40 % y como máximo
     * el 60 % del ejercicio. Con enteros, sin redondeos: 5 * parte >= 2 * total para las dos partes.
     */
    @Override
    public boolean isBalanced() {
        int total = durationMinutes();
        return 5 * technical.durationMinutes() >= 2 * total && 5 * physical.durationMinutes() >= 2 * total;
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
