package com.pizzeria.paiements;

import com.pizzeria.infrastructure.repository.ports.AggregateEvent;

/**
 * @author Matt Stine
 */
interface PaymentEvent extends AggregateEvent {
    PaymentReference getRef();
}
