package com.pizzeria.paiements;

import com.pizzeria.infrastructure.repository.ports.EvenementAggregat;

/**
 * @author Matt Stine
 */
interface EvenementPaiement extends EvenementAggregat {
    ReferencePaiement getRef();
}
