package com.pizzeria.paiements;

import com.pizzeria.infrastructure.repository.ports.DepotAjouterEvenement;
import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
final class PaymentAddedEvent implements EvenementPaiement, DepotAjouterEvenement {
    ReferencePaiement ref;
    Paiement.PaymentState paymentState;
}
