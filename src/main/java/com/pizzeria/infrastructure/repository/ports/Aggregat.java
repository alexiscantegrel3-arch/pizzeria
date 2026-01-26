package com.pizzeria.infrastructure.repository.ports;

import java.util.function.BiFunction;

/**
 * @author Matt Stine
 */
public interface Aggregat<E extends AggregateEvent> {

    Aggregat identity();

    BiFunction<Aggregat, E, Aggregat> accumulatorFunction();

    Reference getRef();

    EtatAggregat etat();

}
