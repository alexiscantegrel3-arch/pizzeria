package com.pizzeria.paiements;

import com.pizzeria.infrastructure.repository.ports.Reference;
import com.pizzeria.infrastructure.domain.services.GenerateurDeReferences;
import lombok.Value;
import org.jmolecules.ddd.annotation.Identity;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * @author Matt Stine
 */
@Value
@ValueObject
public final class ReferencePaiement implements Reference {
    public static final ReferencePaiement IDENTITY = new ReferencePaiement("");
    @Identity
    String reference;

    public ReferencePaiement() {
        reference = GenerateurDeReferences.genererReference();
    }

    @SuppressWarnings("SameParameterValue")
    private ReferencePaiement(String reference) {
        this.reference = reference;
    }
}
