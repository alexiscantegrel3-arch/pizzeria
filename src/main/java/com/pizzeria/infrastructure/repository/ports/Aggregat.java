package com.pizzeria.infrastructure.repository.ports;

import java.util.function.BiFunction;

/**
 * @author Matt Stine
 */
public interface Aggregate<E extends AggregateEvent> {

    Aggregate identity();

    BiFunction<Aggregate, E, Aggregate> accumulatorFunction();

    Reference getRef();

    AggregateState etat();

}
