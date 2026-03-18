package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.repository.ports.Depot;
import org.jmolecules.ddd.annotation.Repository;

import java.util.Set;

@Repository
public interface DepotPizza extends Depot<ReferencePizza, Pizza, Pizza.EtatPizza, EvenementPizza, EvenementPizzaAjoutee> {
    Set<Pizza> rechercherParReferenceDeCommandeCuisine(ReferenceCommandeCuisine kitchenOrderRef);
}
