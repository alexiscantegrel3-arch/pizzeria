package com.pizzeria.livraison;

import com.pizzeria.infrastructure.repository.ports.Reference;
import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
public final class ReferenceCommandeLivraison implements Reference {
	public static final ReferenceCommandeLivraison IDENTITE = new ReferenceCommandeLivraison("");
	private String reference = null;

	@SuppressWarnings("WeakerAccess")
	public ReferenceCommandeLivraison() {
		// Use RefStringGenerator here!
	}

	@SuppressWarnings("SameParameterValue")
	private ReferenceCommandeLivraison(String reference) {
	}

	@Override
	public String getReference() {
		return null;
	}
}
