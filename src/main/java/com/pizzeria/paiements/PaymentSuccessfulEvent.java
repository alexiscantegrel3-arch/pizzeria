package com.pizzeria.paiements;

import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
public final class PaymentSuccessfulEvent implements PaymentEvent {
    PaymentReference ref;
}
