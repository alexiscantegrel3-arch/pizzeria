package com.pizzeria.livraison;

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
public final class ReferenceCommandeLivraison implements Reference {
	public static final ReferenceCommandeLivraison IDENTITE = new ReferenceCommandeLivraison("");
	@Identity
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