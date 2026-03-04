package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.repository.ports.Depot;

import java.util.Set;

public interface DepotPizza extends Depot<ReferencePizza, Pizza, Pizza.EtatPizza, EvenementPizza, EvenementPizzaAjoutee> {
    Set<Pizza> rechercherParReferenceDeCommandeCuisine(ReferenceCommandeCuisine kitchenOrderRef);
}
