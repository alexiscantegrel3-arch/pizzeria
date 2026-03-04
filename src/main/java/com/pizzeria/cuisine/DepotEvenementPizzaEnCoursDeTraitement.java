package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import com.pizzeria.infrastructure.repository.adapters.DepotEvenementsEnCoursDeTraitement;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Dépôt d'événements Pizza en cours de traitement
 */
final class DepotEvenementPizzaEnCoursDeTraitement extends DepotEvenementsEnCoursDeTraitement<ReferencePizza, Pizza, Pizza.EtatPizza, EvenementPizza, EvenementPizzaAjoutee> implements DepotPizza {
    Map<ReferenceCommandeCuisine, Set<ReferencePizza>> index = new HashMap<>();
    private final JournalDesEvenements journalDesEvenements;

    DepotEvenementPizzaEnCoursDeTraitement(JournalDesEvenements journalDesEvenements, Theme pizzas) {
        super(journalDesEvenements, ReferencePizza.class, Pizza.class, Pizza.EtatPizza.class, EvenementPizzaAjoutee.class, pizzas);
        this.journalDesEvenements = journalDesEvenements;
        journalDesEvenements.souscrire(pizzas, evenement -> {
            if (evenement instanceof EvenementPizzaAjoutee) {
                EvenementPizzaAjoutee e = (EvenementPizzaAjoutee) evenement;
                ReferenceCommandeCuisine kitchenRef = e.getState().getReferenceCommandeCuisine();
                index.computeIfAbsent(kitchenRef, k -> new HashSet<>()).add(e.getRef());
            }
        });
    }

    @Override
    public Pizza findByRef(ReferencePizza ref) {
        Pizza pizzaSource = super.findByRef(ref);
        // Reconstruire avec le vrai journalDesEvenements (l'identite() retourne IDENTITY)
        Pizza pizza = Pizza.builder()
                .ref(pizzaSource.getRef())
                .referenceCommandeCuisine(pizzaSource.getReferenceCommandeCuisine())
                .size(pizzaSource.getSize())
                .journalDesEvenements(journalDesEvenements)
                .build();
        // Restaurer l'état (@NonFinal donc mutable)
        try {
            Field etatField = Pizza.class.getDeclaredField("etat");
            etatField.setAccessible(true);
            etatField.set(pizza, pizzaSource.getEtat());
        } catch (NoSuchFieldException | IllegalAccessException ex) {
            throw new IllegalStateException("Impossible de restaurer l'état de la pizza", ex);
        }
        return pizza;
    }

    @Override
    public Set<Pizza> rechercherParReferenceDeCommandeCuisine(ReferenceCommandeCuisine kitchenOrderRef) {
        Set<ReferencePizza> refs = index.get(kitchenOrderRef);
        if (refs == null) {
            return new HashSet<>();
        }
        return refs.stream()
                .map(this::findByRef)
                .collect(Collectors.toSet());
    }
}