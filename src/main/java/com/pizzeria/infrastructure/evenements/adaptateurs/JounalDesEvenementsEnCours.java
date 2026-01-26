package com.pizzeria.infrastructure.evenements.adaptateurs;

import com.pizzeria.infrastructure.evenements.ports.Evenement;
import com.pizzeria.infrastructure.evenements.ports.GestionnaireEvenements;
import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.evenements.ports.Theme;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.*;

/**
 * @author Matt Stine
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class JounalDesEvenementsEnCours implements JournalDesEvenements {
    private final Map<Theme, Set<GestionnaireEvenements>> topics = new HashMap<>();
    private final Map<Theme, List<Evenement>> events = new HashMap<>();
    private static JounalDesEvenementsEnCours singleton;

    public static JounalDesEvenementsEnCours instance() {
        if (singleton == null) {
            singleton = new JounalDesEvenementsEnCours();
        }
        return singleton;
    }

    @Override
    public void publier(Theme theme, Evenement evenement) {
        List<Evenement> evenements = this.events.computeIfAbsent(theme, k -> new ArrayList<>());
        evenements.add(evenement);
        Set<GestionnaireEvenements> subscribers = this.topics.computeIfAbsent(theme, k -> new HashSet<>());
        subscribers
                .forEach(subscriber -> subscriber.gererEvenement(evenement));
    }

    @Override
    public void souscrire(Theme theme, GestionnaireEvenements handler) {
        Set<GestionnaireEvenements> subscribers = this.topics.computeIfAbsent(theme, k -> new HashSet<>());
        subscribers.add(handler);
    }

    @Override
    public int getNumberOfSubscribers(Theme theme) {
        return this.topics.computeIfAbsent(theme, k -> new HashSet<>()).size();
    }

    @Override
    public List<Evenement> eventsBy(Theme theme) {
        return this.events.computeIfAbsent(theme, k -> new ArrayList<>());
    }

    public void purgeSubscribers() {
        this.topics.clear();
    }

    public void purgeEvents() {
        this.events.clear();
    }
}
