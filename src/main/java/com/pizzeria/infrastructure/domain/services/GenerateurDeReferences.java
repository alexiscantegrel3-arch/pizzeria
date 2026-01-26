package com.pizzeria.infrastructure.domain.services;

import java.util.UUID;

/**
 * @author Matt Stine
 */
public final class GenerateurDeReferences {
    public static String genererReference() {
        return UUID.randomUUID().toString().toUpperCase();
    }
}
