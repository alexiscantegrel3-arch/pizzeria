package com.pizzeria.paiements;

import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
final class PaymentFailedEvent implements PaymentEvent {
    PaymentReference ref;
}
