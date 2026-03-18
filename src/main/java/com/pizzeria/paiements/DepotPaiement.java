package com.pizzeria.paiements;

import com.pizzeria.infrastructure.repository.ports.Depot;
import org.jmolecules.ddd.annotation.Repository;

/**
 * @author Matt Stine
 */
@Repository
interface DepotPaiement extends Depot<ReferencePaiement, Paiement, Paiement.PaymentState, EvenementPaiement, PaymentAddedEvent> {
}
