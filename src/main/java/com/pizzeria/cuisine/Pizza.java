package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.evenements.ports.JournalDesEvenements;
import com.pizzeria.infrastructure.repository.ports.Aggregat;
import com.pizzeria.infrastructure.repository.ports.EtatAggregat;
import lombok.Builder;
import lombok.NonNull;
import lombok.Value;
import lombok.experimental.NonFinal;

import java.util.function.BiFunction;

@Value
public final class Pizza implements Aggregat {
    ReferencePizza ref;
    ReferenceCommandeCuisine referenceCommandeCuisine;
    Size size;
    JournalDesEvenements journalDesEvenements;
    @NonFinal
    Etat etat;

    @Builder
    private Pizza(@NonNull ReferencePizza ref,
                  @NonNull ReferenceCommandeCuisine referenceCommandeCuisine,
                  @NonNull Size size,
                  @NonNull JournalDesEvenements journalDesEvenements) {
        this.ref = ref;
        this.referenceCommandeCuisine = referenceCommandeCuisine;
        this.size = size;
        this.journalDesEvenements = journalDesEvenements;

        this.etat = Etat.NOUVELLE;
    }

    /**
     * Private no-args ctor to support reflection ONLY.
     */
    @SuppressWarnings("unused")
    private Pizza() {
        this.ref = null;
        this.referenceCommandeCuisine = null;
        this.size = null;
        this.journalDesEvenements = null;
    }

    public boolean estNouvelle() {
        return false;
    }

    void commencerPreparation() {
    }

    boolean estEnPreparation() {
        return false;
    }

    void terminerPreparation() {
    }

    boolean aFiniPreparation() {
        return false;
    }

    void commencerCuisson() {
    }

    boolean estEnCuisson() {
        return false;
    }

    void terminerCuisson() {
    }

    boolean estCuite() {
        return false;
    }

    @Override
    public Pizza identite() {
        return null;
    }

    @Override
    public BiFunction<Pizza, EvenementPizza, Pizza> accumulatorFunction() {
        return new Accumulator();
    }

    @Override
    public ReferencePizza getRef() {
        return ref;
    }

    @Override
    public EtatPizza etat() {
        return null;
    }

    enum Size {
        IDENTITE, PETITE, MOYENNE, GRANDE
    }

    enum Etat {
        NOUVELLE,
        EN_PREPARATION,
        DRESSEE,
        EN_CUISSON,
        CUITE
    }

    private static class Accumulator implements BiFunction<Pizza, EvenementPizza, Pizza> {

        @Override
        public Pizza apply(Pizza pizza, EvenementPizza evenementPizza) {
            return null;
        }
    }

    @Value
    static class EtatPizza implements EtatAggregat {
    }
}
