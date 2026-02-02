package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.infrastructure.repository.adapters.DepotEvenementsEnCoursDeTraitement;

import java.util.Set;

/**
 * Dépôt d'événements Pizza en cours de traitement
 */
final class DepotEvenementPizzaEnCoursDeTraitement extends DepotEvenementsEnCoursDeTraitement<ReferencePizza, Pizza, Pizza.EtatPizza, EvenementPizza, EvenementPizzaAjoutee> implements DepotPizza {

    DepotEvenementPizzaEnCoursDeTraitement(JournalDesEvenements journalDesEvenements, Theme pizzas) {
        super(journalDesEvenements, ReferencePizza.class, Pizza.class, Pizza.EtatPizza.class, EvenementPizzaAjoutee.class, pizzas);
    }

    @Override
    public Set<Pizza> rechercherParReferenceDeCommandeCuisine(ReferenceCommandeCuisine kitchenOrderRef) {
        return null;
    }
}
