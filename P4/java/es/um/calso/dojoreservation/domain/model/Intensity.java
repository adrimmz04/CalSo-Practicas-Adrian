package es.um.calso.dojoreservation.domain.model;

/** Intensidad de un ejercicio físico. */
public enum Intensity {
    LOW,
    MEDIUM,
    HIGH;

    /**
     * Indica si esta intensidad está permitida para el nivel de la sesión (CA-02.3):
     * BEGINNER admite LOW; INTERMEDIATE, LOW y MEDIUM; ADVANCED, todas.
     */
    public boolean isAllowedFor(TrainingLevel level) {
        return switch (level) {
            case BEGINNER -> this == LOW;
            case INTERMEDIATE -> this != HIGH;
            case ADVANCED -> true;
        };
    }
}
