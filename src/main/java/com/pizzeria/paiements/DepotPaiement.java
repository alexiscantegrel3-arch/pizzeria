package com.pizzeria.paiements;

import com.pizzeria.infrastructure.repository.ports.Depot;

/**
 * @author Matt Stine
 */
interface DepotPaiement extends Depot<ReferencePaiement, Paiement, Paiement.PaymentState, EvenementPaiement, PaymentAddedEvent> {
}
