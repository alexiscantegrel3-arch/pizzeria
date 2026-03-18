package com.pizzeria.paiements;

import com.pizzeria.infrastructure.domain.valuetypes.Montant;
import org.jmolecules.ddd.annotation.Service;

/**
 * @author Matt Stine
 */
@Service
public interface ServicePaiement {
    ReferencePaiement createPaymentOf(Montant of);

    void requestPaymentFor(ReferencePaiement ref);
}
