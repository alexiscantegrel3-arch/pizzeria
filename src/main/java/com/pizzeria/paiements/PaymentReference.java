package com.pizzeria.paiements;

import com.pizzeria.infrastructure.repository.ports.Reference;
import com.pizzeria.infrastructure.domain.services.RefStringGenerator;
import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
public final class PaymentReference implements Reference {
    public static final PaymentReference IDENTITY = new PaymentReference("");
    String reference;

    public PaymentReference() {
        reference = RefStringGenerator.generateRefString();
    }

    @SuppressWarnings("SameParameterValue")
    private PaymentReference(String reference) {
        this.reference = reference;
    }
}
