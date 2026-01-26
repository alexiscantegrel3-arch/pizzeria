package com.pizzeria.paiements;

/**
 * @author Matt Stine
 */
interface ProcesseurDePaiement {
    ProcesseurDePaiement IDENTITY = payment -> {
        throw new RuntimeException("Not implemented!");
    };

    @SuppressWarnings({"EmptyMethod", "unused"})
    void request(Paiement paiement);
}
