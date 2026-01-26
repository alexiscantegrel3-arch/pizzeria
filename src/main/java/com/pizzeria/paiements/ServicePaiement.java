package com.pizzeria.paiements;

import com.pizzeria.infrastructure.domain.valuetypes.Montant;

/**
 * @author Matt Stine
 */
public interface ServicePaiement {
    ReferencePaiement createPaymentOf(Montant of);

    void requestPaymentFor(ReferencePaiement ref);
}
