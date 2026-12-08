package es.um.calso.dojoreservation.application;

import java.util.Objects;
import java.util.Optional;

import es.um.calso.dojoreservation.domain.model.RejectionReason;

/**
 * Resultado informativo del registro de una propuesta: aceptada o rechazada con su motivo.
 */
public final class RegistrationResult {

    private static final RegistrationResult ACCEPTED = new RegistrationResult(null);

    private final RejectionReason rejectionReason;

    private RegistrationResult(RejectionReason rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public static RegistrationResult accepted() {
        return ACCEPTED;
    }

    public static RegistrationResult rejected(RejectionReason reason) {
        return new RegistrationResult(Objects.requireNonNull(reason, "Rejection reason is required"));
    }

    public boolean isAccepted() {
        return rejectionReason == null;
    }

    public Optional<RejectionReason> rejectionReason() {
        return Optional.ofNullable(rejectionReason);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof RegistrationResult result && rejectionReason == result.rejectionReason;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(rejectionReason);
    }

    @Override
    public String toString() {
        return isAccepted() ? "ACCEPTED" : "REJECTED(" + rejectionReason + ")";
    }
}
