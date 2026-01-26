package com.pizzeria.paiements;

import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
final class PaymentRequestedEvent implements EvenementPaiement {
    ReferencePaiement ref;
}
