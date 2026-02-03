package com.pizzeria.paiements;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class ProcesseurDePaiementFactice implements ProcesseurDePaiement {
    private static ProcesseurDePaiementFactice singleton;

    public static ProcesseurDePaiementFactice instance() {
        if (singleton == null) {
            singleton = new ProcesseurDePaiementFactice();
        }
        return singleton;
    }

    @Override
    public void request(Paiement paiement) {
        // Do nothing
    }
}
