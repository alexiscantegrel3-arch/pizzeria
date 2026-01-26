package com.pizzeria.infrastructure.evenements.adaptateurs;

import com.pizzeria.infrastructure.evenements.ports.Evenement;
import com.pizzeria.infrastructure.evenements.ports.GestionnaireEvenements;

/**
 * @author Matt Stine
 */
abstract class VerifiableEventHandler implements GestionnaireEvenements {
    @SuppressWarnings("WeakerAccess")
    protected boolean invoked = false;

    static VerifiableEventHandler of(GestionnaireEvenements gestionnaireEvenements) {
        return new VerifiableEventHandler() {
            @Override
            public void gererEvenement(Evenement e) {
                this.invoked = true;
                gestionnaireEvenements.gererEvenement(e);
            }
        };
    }

    boolean isInvoked() {
        return invoked;
    }
}
