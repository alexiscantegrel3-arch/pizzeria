package com.pizzeria.infrastructure.repository.ports;

import com.pizzeria.infrastructure.evenements.ports.Evenement;

/**
 * @author Matt Stine
 */
public interface EvenementAgregat extends Evenement {
    @SuppressWarnings("EmptyMethod")
    Reference getRef();
}
