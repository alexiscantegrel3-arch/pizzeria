package com.pizzeria.livraison;

import com.pizzeria.infrastructure.repository.ports.Reference;
import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
public final class DeliveryOrderReference implements Reference {
	public static final DeliveryOrderReference IDENTITY = new DeliveryOrderReference("");
	private String reference = null;

	@SuppressWarnings("WeakerAccess")
	public DeliveryOrderReference() {
		// Use RefStringGenerator here!
	}

	@SuppressWarnings("SameParameterValue")
	private DeliveryOrderReference(String reference) {
	}

	@Override
	public String getReference() {
		return null;
	}
}
