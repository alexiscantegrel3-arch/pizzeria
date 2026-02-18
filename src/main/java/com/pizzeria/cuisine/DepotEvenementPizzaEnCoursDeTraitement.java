package com.pizzeria.cuisine;

import com.pizzeria.commandes.ReferenceCommandeEnLigne;
import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.infrastructure.repository.adapters.DepotEvenementsEnCoursDeTraitement;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Dépôt d'événements Pizza en cours de traitement
 */
final class DepotEvenementPizzaEnCoursDeTraitement extends DepotEvenementsEnCoursDeTraitement<ReferencePizza, Pizza, Pizza.EtatPizza, EvenementPizza, EvenementPizzaAjoutee> implements DepotPizza {
    Map<ReferenceCommandeCuisine, ReferencePizza> index = new HashMap<>();

    DepotEvenementPizzaEnCoursDeTraitement(JournalDesEvenements journalDesEvenements, Theme pizzas) {
        super(journalDesEvenements, ReferencePizza.class, Pizza.class, Pizza.EtatPizza.class, EvenementPizzaAjoutee.class, pizzas);
        journalDesEvenements.souscrire(pizzas, evenement -> {
            if (evenement instanceof EvenementPizzaAjoutee) {
                EvenementPizzaAjoutee e = (EvenementPizzaAjoutee) evenement;
                index.put(e.getState().getReferenceCommandeCuisine(), e.getRef());
            }
        });
    }

    @Override
    public Set<Pizza> rechercherParReferenceDeCommandeCuisine(ReferenceCommandeCuisine kitchenOrderRef) {
        ReferencePizza ref = index.get(kitchenOrderRef);
        if (ref == null) {
            return null;
        }
        return Collections.singleton(findByRef(ref));
    }
}