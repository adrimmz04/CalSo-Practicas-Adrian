package es.um.calso.dojoreservation.domain.model;

/** Intensidad de un ejercicio físico. */
public enum Intensity {
    LOW,
    MEDIUM,
    HIGH;

    /** Indica si esta intensidad está permitida para el nivel de la sesión. */
    public boolean isAllowedFor(TrainingLevel level) {
        return this == LOW || level != TrainingLevel.BEGINNER;
    }
}
