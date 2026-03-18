package com.pizzeria.livraison;

import com.pizzeria.infrastructure.domain.services.GenerateurDeReferences;
import com.pizzeria.infrastructure.repository.ports.Reference;
import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
public final class ReferenceCommandeLivraison implements Reference {
	public static final ReferenceCommandeLivraison IDENTITE = new ReferenceCommandeLivraison("");
	String reference;

	@SuppressWarnings("WeakerAccess")
	public ReferenceCommandeLivraison() {
		this.reference = GenerateurDeReferences.genererReference();
	}

	@SuppressWarnings("SameParameterValue")
	private ReferenceCommandeLivraison(String reference) {
		this.reference = reference;
	}

	@Override
	public String getReference() {
		return reference;
	}
}