package com.pizzeria.infrastructure.repository.ports;

import java.util.function.BiFunction;

/**
 * @author Matt Stine
 */
public interface Agregat<E extends EvenementAgregat> {

    Agregat identite();

    BiFunction<Agregat, E, Agregat> fonctionAccumulateur();

    Reference getRef();

    EtatAgregat etat();

}
