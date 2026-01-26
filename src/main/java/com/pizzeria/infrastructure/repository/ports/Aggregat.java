package com.pizzeria.infrastructure.repository.ports;

import java.util.function.BiFunction;

/**
 * @author Matt Stine
 */
public interface Aggregat<E extends EvenementAggregat> {

    Aggregat identite();

    BiFunction<Aggregat, E, Aggregat> accumulatorFunction();

    Reference getRef();

    EtatAggregat etat();

}
