package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.repository.ports.Reference;
import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
public final class ReferenceCommandeCuisine implements Reference {
    public static final ReferenceCommandeCuisine IDENTITY = new ReferenceCommandeCuisine("");
    private String reference = null;

    public ReferenceCommandeCuisine() {
        // Use RefStringGenerator here!
    }

    @SuppressWarnings("SameParameterValue")
    private ReferenceCommandeCuisine(String reference) {
    }

    @Override
    public String getReference() {
        return reference;
    }
}
