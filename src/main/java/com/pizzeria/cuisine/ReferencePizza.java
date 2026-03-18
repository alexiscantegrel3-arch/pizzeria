package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.domain.services.GenerateurDeReferences;
import com.pizzeria.infrastructure.repository.ports.Reference;
import lombok.Value;
import org.jmolecules.ddd.annotation.Identity;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * @author Matt Stine
 */
@Value
@ValueObject
public final class ReferencePizza implements Reference {
    public static final ReferencePizza IDENTITE = new ReferencePizza("");
    @Identity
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
