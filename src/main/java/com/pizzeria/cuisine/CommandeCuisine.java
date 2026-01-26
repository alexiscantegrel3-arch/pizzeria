package com.pizzeria.cuisine;

import com.pizzeria.infrastructure.events.ports.EventLog;
import com.pizzeria.infrastructure.repository.ports.Aggregate;
import com.pizzeria.infrastructure.repository.ports.AggregateState;
import com.pizzeria.commandes.OnlineOrderReference;
import lombok.Builder;
import lombok.NonNull;
import lombok.Singular;
import lombok.Value;
import lombok.experimental.NonFinal;

import java.util.List;
import java.util.function.BiFunction;

@Value
public final class CommandeCuisine implements Aggregate {
    ReferenceCommandeCuisine ref;
    OnlineOrderReference onlineOrderRef;
    List<Pizza> pizzas;
    EventLog $eventLog;
    @NonFinal
    Etat etat;

    @Builder
    private CommandeCuisine(@NonNull ReferenceCommandeCuisine ref, @NonNull OnlineOrderReference onlineOrderRef, @Singular List<Pizza> pizzas, @NonNull EventLog eventLog) {
        this.ref = ref;
        this.onlineOrderRef = onlineOrderRef;
        this.pizzas = pizzas;
        this.$eventLog = eventLog;

        this.etat = Etat.NOUVELLE;
    }

    /**
     * Private no-args ctor to support reflection ONLY.
     */
    @SuppressWarnings("unused")
    private CommandeCuisine() {
        this.ref = null;
        this.onlineOrderRef = null;
        this.pizzas = null;
        this.$eventLog = null;
    }

    public boolean isNew() {
        return false;
    }

    void startPrep() {
    }

    boolean isPrepping() {
        return false;
    }

    void startBake() {
    }

    boolean isBaking() {
        return false;
    }

    void startAssembly() {
    }

    boolean hasStartedAssembly() {
        return false;
    }

    void finishAssembly() {
    }

    boolean hasFinishedAssembly() {
        return false;
    }

    @Override
    public CommandeCuisine identity() {
        return null;
    }

    @Override
    public BiFunction<CommandeCuisine, KitchenOrderEvent, CommandeCuisine> accumulatorFunction() {
        return new Accumulator();
    }

    @Override
    public OrderState etat() {
        return null;
    }

    enum Etat {
        NOUVELLE,
        EN_PREPARATION,
        EN_CUISSON,
        EN_ASSEMBLAGE,
        ASSEMBLEE
    }

    private static class Accumulator implements BiFunction<CommandeCuisine, KitchenOrderEvent, CommandeCuisine> {

        @Override
        public CommandeCuisine apply(CommandeCuisine commandeCuisine, KitchenOrderEvent kitchenOrderEvent) {
            return null;
        }

    }

    /*
     * Pizza Value Object for OnlineOrder Details Only
     */
    @Value
    public static final class Pizza {
        Taille taille;

        @Builder
        private Pizza(@NonNull CommandeCuisine.Pizza.Taille taille) {
            this.taille = taille;
        }

        public enum Taille {
            PETITE, MOYENNE, GRANDE
        }
    }

    @Value
    static class OrderState implements AggregateState {
    }
}
