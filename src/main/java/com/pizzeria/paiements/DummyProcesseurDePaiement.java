package com.pizzeria.paiements;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class DummyProcesseurDePaiement implements ProcesseurDePaiement {
    private static DummyProcesseurDePaiement singleton;

    public static DummyProcesseurDePaiement instance() {
        if (singleton == null) {
            singleton = new DummyProcesseurDePaiement();
        }
        return singleton;
    }

    @Override
    public void request(Paiement paiement) {
        // Do nothing
    }
}
