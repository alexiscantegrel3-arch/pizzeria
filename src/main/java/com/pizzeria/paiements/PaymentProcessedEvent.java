package com.pizzeria.paiements;

import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
final class PaymentProcessedEvent implements EvenementPaiement {
    ReferencePaiement ref;
    Status status;

    boolean isSuccessful() {
        return status == Status.SUCCESSFUL;
    }

    boolean isFailed() {
        return status == Status.FAILED;
    }

    public enum Status {
        SUCCESSFUL, FAILED
    }
}
