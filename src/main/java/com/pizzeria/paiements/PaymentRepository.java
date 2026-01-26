package com.pizzeria.paiements;

import com.pizzeria.infrastructure.repository.ports.Depot;

/**
 * @author Matt Stine
 */
interface PaymentRepository extends Depot<PaymentReference, Payment, Payment.PaymentState, PaymentEvent, PaymentAddedEvent> {
}
