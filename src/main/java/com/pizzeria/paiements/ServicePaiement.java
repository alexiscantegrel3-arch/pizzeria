package com.pizzeria.paiements;

import com.pizzeria.infrastructure.domain.valuetypes.Amount;

/**
 * @author Matt Stine
 */
public interface PaymentService {
    PaymentReference createPaymentOf(Amount of);

    void requestPaymentFor(PaymentReference ref);
}
