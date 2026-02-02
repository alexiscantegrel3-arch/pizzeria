package com.pizzeria.infrastructure.repository.ports;

public interface Depot<K extends Reference, T extends Agregat, S extends EtatAgregat, U extends EvenementAgregat, V extends DepotAjouterEvenement> {
    K nextIdentity();

    void add(T aggregateInstance);

    T findByRef(K ref);
}
