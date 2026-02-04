package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.domain.services.GenerateurDeReferences;
import com.pizzeria.infrastructure.repository.ports.Reference;
import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
public final class ReferencePizza implements Reference {
    public static final ReferencePizza IDENTITE = new ReferencePizza("");
    String reference;

    public ReferencePizza() {
        this.reference = GenerateurDeReferences.genererReference();
    }

    @SuppressWarnings("SameParameterValue")
    private ReferencePizza(String reference) {
        this.reference = reference;
    }

    @Override
    public String getReference() {
        return reference;
    }
}
