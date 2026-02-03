package com.pizzeria.paiements;

import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.infrastructure.repository.adapters.DepotEvenementsEnCoursDeTraitement;

/**
 * @author Matt Stine
 */
final class DepotEvenementsPaiementEnCoursDeTraitement extends DepotEvenementsEnCoursDeTraitement<ReferencePaiement, Paiement, Paiement.PaymentState, EvenementPaiement, PaymentAddedEvent> implements DepotPaiement {
    DepotEvenementsPaiementEnCoursDeTraitement(JournalDesEvenements journalDesEvenements,
                                               Theme theme) {
        super(journalDesEvenements, ReferencePaiement.class, Paiement.class, Paiement.PaymentState.class, PaymentAddedEvent.class, theme);
    }
}
