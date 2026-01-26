package com.pizzeria.infrastructure.repository.ports;

public interface Depot<K extends Reference, T extends Aggregat, S extends EtatAggregat, U extends EvenementAggregat, V extends DepotAjouterEvenement> {
    K nextIdentity();

    void add(T aggregateInstance);

    T findByRef(K ref);
}
