package com.pizzeria.commandes;

import com.pizzeria.paiements.PaymentReference;
import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
final class PaymentRefAssignedEvent implements OnlineOrderEvent {
    OnlineOrderReference ref;
    PaymentReference paymentRef;
}
