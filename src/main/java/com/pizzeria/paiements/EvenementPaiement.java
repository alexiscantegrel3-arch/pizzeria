package com.pizzeria.paiements;

import com.pizzeria.infrastructure.repository.ports.EvenementAgregat;

/**
 * @author Matt Stine
 */
interface EvenementPaiement extends EvenementAgregat {
    ReferencePaiement getRef();
}
