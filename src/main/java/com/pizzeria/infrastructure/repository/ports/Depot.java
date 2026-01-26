package com.pizzeria.infrastructure.repository.ports;

public interface Depot<K extends Reference, T extends Aggregat, S extends EtatAggregat, U extends AggregateEvent, V extends RepositoryAddEvent> {
    K nextIdentity();

    void add(T aggregateInstance);

    T findByRef(K ref);
}
