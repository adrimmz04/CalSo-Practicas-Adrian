package es.um.calso.dojoreservation.domain.model;

/**
 * Ejercicio físico con una intensidad.
 */
public record PhysicalExercise(String description, int durationMinutes, Intensity intensity)
        implements Exercise {

    @Override
    public boolean isIntensityAllowedFor(TrainingLevel level) {
        return intensity.isAllowedFor(level);
    }
}
