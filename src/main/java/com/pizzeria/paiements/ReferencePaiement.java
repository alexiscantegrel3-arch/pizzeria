package com.pizzeria.paiements;

import com.pizzeria.infrastructure.repository.ports.Reference;
import com.pizzeria.infrastructure.domain.services.GenerateurDeReferences;
import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
public final class ReferencePaiement implements Reference {
    public static final ReferencePaiement IDENTITY = new ReferencePaiement("");
    String reference;

    public ReferencePaiement() {
        reference = GenerateurDeReferences.genererReference();
    }

    @SuppressWarnings("SameParameterValue")
    private ReferencePaiement(String reference) {
        this.reference = reference;
    }
}
