package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.events.ports.EventLog;
import com.pizzeria.infrastructure.repository.ports.Aggregate;
import com.pizzeria.infrastructure.repository.ports.AggregateState;
import lombok.Builder;
import lombok.NonNull;
import lombok.Value;
import lombok.experimental.NonFinal;

import java.util.function.BiFunction;

@Value
public final class Pizza implements Aggregate {
    ReferencePizza ref;
    ReferenceCommandeCuisine kitchenOrderRef;
    Size size;
    EventLog $eventLog;
    @NonFinal
    Etat etat;

    @Builder
    private Pizza(@NonNull ReferencePizza ref,
                  @NonNull ReferenceCommandeCuisine kitchenOrderRef,
                  @NonNull Size size,
                  @NonNull EventLog eventLog) {
        this.ref = ref;
        this.kitchenOrderRef = kitchenOrderRef;
        this.size = size;
        this.$eventLog = eventLog;

        this.etat = Etat.NOUVELLE;
    }

    /**
     * Private no-args ctor to support reflection ONLY.
     */
    @SuppressWarnings("unused")
    private Pizza() {
        this.ref = null;
        this.kitchenOrderRef = null;
        this.size = null;
        this.$eventLog = null;
    }

    public boolean isNew() {
        return false;
    }

    void startPrep() {
    }

    boolean estEnPreparation() {
        return false;
    }

    void finishPrep() {
    }

    boolean hasFinishedPrep() {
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
    public Pizza identity() {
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
    static class EtatPizza implements AggregateState {
    }
}
