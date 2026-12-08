package es.um.calso.dojoreservation.domain.model;

/**
 * Ejercicio físico con una intensidad.
 */
public record PhysicalExercise(String description, int durationMinutes, Intensity intensity)
        implements Exercise {
}
