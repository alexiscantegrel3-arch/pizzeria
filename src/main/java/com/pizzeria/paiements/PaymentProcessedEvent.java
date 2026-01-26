package com.pizzeria.paiements;

import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
final class PaymentProcessedEvent implements PaymentEvent {
    PaymentReference ref;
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
