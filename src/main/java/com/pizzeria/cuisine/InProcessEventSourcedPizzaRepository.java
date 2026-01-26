package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.events.ports.EventLog;
import com.pizzeria.infrastructure.events.ports.Topic;
import com.pizzeria.infrastructure.repository.adapters.InProcessEventSourcedRepository;

import java.util.Set;

final class InProcessEventSourcedPizzaRepository extends InProcessEventSourcedRepository<ReferencePizza, Pizza, Pizza.EtatPizza, EvenementPizza, EvenementPizzaAjoutee> implements DepotPizza {

    InProcessEventSourcedPizzaRepository(EventLog eventLog, Topic pizzas) {
        super(eventLog, ReferencePizza.class, Pizza.class, Pizza.EtatPizza.class, EvenementPizzaAjoutee.class, pizzas);
    }

    @Override
    public Set<Pizza> findPizzasByKitchenOrderRef(ReferenceCommandeCuisine kitchenOrderRef) {
        return null;
    }
}
