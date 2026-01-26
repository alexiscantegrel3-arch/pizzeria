package com.pizzeria.infrastructure.evenements.ports;

import java.util.List;

/**
 * Journal des évènements
 * @author Matt Stine
 */
public interface JournalDesEvenements {

    JournalDesEvenements IDENTITY = new JournalDesEvenements() {
        @Override
        public void publier(Theme theme, Evenement evenement) {
            throw new RuntimeException("Not implemented!");
        }

        @Override
        public void souscrire(Theme theme, GestionnaireEvenements handler) {
            throw new RuntimeException("Not implemented!");
        }

        @Override
        public int getNumberOfSubscribers(Theme theme) {
            return -1;
        }

        @Override
        public List<Evenement> eventsBy(Theme theme) {
            return null;
        }
    };

    void publier(Theme theme, Evenement evenement);

    void souscrire(Theme theme, GestionnaireEvenements handler);

    @SuppressWarnings("unused")
    int getNumberOfSubscribers(Theme theme);

    List<Evenement> eventsBy(Theme theme);

}
