package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.repository.ports.Reference;
import lombok.Value;

/**
 * @author Matt Stine
 */
@Value
public final class ReferencePizza implements Reference {
    public static final ReferencePizza IDENTITE = new ReferencePizza("");
    String reference = null;

    public ReferencePizza() {
        // Use RefStringGenerator here!
    }

    @SuppressWarnings("SameParameterValue")
    private ReferencePizza(String reference) {
    }

    @Override
    public String getReference() {
        return reference;
    }
}
