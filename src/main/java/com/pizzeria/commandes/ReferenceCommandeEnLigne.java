package com.pizzeria.commandes;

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
public final class ReferenceCommandeEnLigne implements Reference {
    public static final ReferenceCommandeEnLigne IDENTITY = new ReferenceCommandeEnLigne();
    @Identity
    String reference;

    public ReferenceCommandeEnLigne() {
        reference = GenerateurDeReferences.genererReference();
    }

    public ReferenceCommandeEnLigne(String reference) {
        this.reference = reference;
    }

    @Override
    public String getReference() {
        return reference;
    }
}
