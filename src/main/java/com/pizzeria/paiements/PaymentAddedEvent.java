package com.pizzeria.paiements;

import com.pizzeria.infrastructure.repository.ports.RepositoryAddEvent;
import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
final class PaymentAddedEvent implements PaymentEvent, RepositoryAddEvent {
    PaymentReference ref;
    Payment.PaymentState paymentState;
}
