package com.pizzeria.commandes;

import com.pizzeria.infrastructure.domain.services.RefStringGenerator;
import com.pizzeria.infrastructure.repository.ports.Reference;
import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
public final class OnlineOrderReference implements Reference {
    public static final OnlineOrderReference IDENTITY = new OnlineOrderReference("");
    String reference;

    public OnlineOrderReference() {
        reference = RefStringGenerator.generateRefString();
    }

    public OnlineOrderReference(String reference) {
        this.reference = reference;
    }

    @Override
    public String getReference() {
        return reference;
    }
}
